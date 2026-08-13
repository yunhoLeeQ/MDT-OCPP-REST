# BootNotification ICCID를 charger.lte_num에 저장하는 설계

## 1. 목적

OCPP 1.6 `BootNotification.req`의 선택 필드인 `iccid`를 MOG 데이터베이스의 `charger.lte_num`에 저장한다. 이 요구사항에서 `lte_num`은 LTE 전화번호(MSISDN)가 아니라 SIM 카드 식별번호인 ICCID를 보관하는 필드로 사용한다.

## 2. 확정 요구사항

- 저장 원본은 수신한 `BootNotificationRequest.iccid`다. `v_csms_boot`에서 조회한 충전기 마스터의 ICCID는 사용하지 않는다.
- ICCID의 앞뒤 공백을 제거한 값을 저장한다.
- ICCID가 `null`, 빈 문자열 또는 공백 문자열이면 기존 `lte_num`을 유지한다.
- 유효한 ICCID가 기존 `lte_num`과 다르면 새 값으로 덮어쓴다.
- 유효한 ICCID가 기존 값과 같으면 저장하지 않는다.
- 같은 `stationcode + chargerid`에 속한 모든 outlet 행에 동일한 ICCID를 적용한다.
- MOG DB 조회 또는 저장 실패는 BootNotification 응답을 실패시키지 않는다.
- 기존 BootNotification 승인·거절 판단과 응답 생성 규칙은 변경하지 않는다.

## 3. 현재 코드와 변경 경계

`BootNotificationRequestHandler`는 이미 BootNotification의 `firmwareVersion`을 읽고 다음 순서로 `charger.software_version`을 갱신한다.

1. `CsmsBoot` 마스터에서 충전소 ID와 충전기 ID를 구한다.
2. `ChargerRepository.findAllByStationCodeAndChargerId()`로 outlet 행 전체를 조회한다.
3. 조회한 각 `Charger` 엔티티를 저장한다.

`Charger` 엔티티에는 `lte_num`과 매핑된 `lteNum` 필드가 이미 있으므로 새 엔티티 필드나 Repository 조회 조건은 필요하지 않다. 변경 범위는 기존 충전기 정보 갱신 블록을 정리하고 ICCID 동기화를 추가하는 것으로 제한한다.

## 4. 검토한 접근법

### 4.1 선택: 핸들러 내부 동기화 메서드

BootNotification 핸들러 안에 충전기 정보 동기화 메서드를 두고 펌웨어 버전과 ICCID를 각각 독립적으로 검사한다. 현재 구조에 맞으면서 `firmwareVersion` 존재 여부에 ICCID 저장이 잘못 종속되는 것을 방지할 수 있어 이 방식을 선택한다.

### 4.2 미선택: 기존 펌웨어 블록에 ICCID 처리만 추가

변경량은 작지만 기존 조건이 펌웨어 버전 유효성에 묶여 있다. ICCID만 포함된 전문을 누락할 가능성이 있고 핸들러 내부 조건이 복잡해진다.

### 4.3 미선택: Repository 벌크 UPDATE

한 번의 SQL로 갱신할 수 있지만 일반적으로 outlet 행 수가 적어 성능 이점이 작다. 필드별 유효성 검사와 변경 감지가 Repository로 분산되고 JPA 엔티티 생명주기를 우회하므로 적용하지 않는다.

## 5. 처리 구조

`BootNotificationRequestHandler.handleMessage()`에서 이력 저장을 완료한 후 기존 충전기 정보 갱신 구간에서 동기화 메서드를 호출한다. 동기화 실패를 잡는 예외 경계는 BootNotification 응답 생성보다 앞에 두되, 예외를 다시 던지지 않아 응답 흐름을 보존한다.

동기화 메서드는 다음 입력과 책임을 가진다.

- 입력: `ReqHandleInfo<BootNotificationRequest>`, `CsmsBoot`, `BootNotificationRequest`
- 조회 키: `master.key.rechgstID`와 정수로 변환한 `master.key.rechgrID`
- 대상: `findAllByStationCodeAndChargerId(stationCode, chargerId)`가 반환한 모든 행
- 책임: 펌웨어 버전과 ICCID의 정규화, 변경 비교, 변경 행 수집 및 일괄 저장

펌웨어와 ICCID는 서로 독립적으로 처리한다.

- 유효한 `firmwareVersion`이 기존 `softwareVersion`과 다르면 변경한다.
- 유효한 `iccid`가 기존 `lteNum`과 다르면 변경한다.
- 둘 중 하나라도 변경된 행만 저장 대상에 포함한다.
- 저장 대상이 없으면 `saveAll()`을 호출하지 않는다.

기존 Repository 메서드와 `Charger.lteNum` 매핑을 그대로 사용한다. 새 테이블이나 새 컬럼은 만들지 않는다.

## 6. 데이터 흐름

1. WebSocket 서버가 BootNotification 전문을 REST 서버에 전달한다.
2. 요청 레지스트리가 `station ID + charger ID`로 `CsmsBoot` 마스터를 조회한다.
3. 핸들러가 수신 payload를 `BootNotificationRequest`로 역직렬화한다.
4. 핸들러가 기존 Boot 이력을 저장한다.
5. 마스터와 payload가 모두 있으면 충전기 정보 동기화를 실행한다.
6. payload의 ICCID를 앞뒤 공백 제거 후 검사한다.
7. `stationcode + chargerid`로 모든 `charger` outlet 행을 조회한다.
8. 기존 값과 다른 필드만 엔티티에 반영하고 변경된 행만 일괄 저장한다.
9. 성공 또는 실패 처리 이력을 남긴다.
10. 동기화 결과와 무관하게 기존 규칙으로 BootNotification 응답을 전송한다.

## 7. 오류 처리와 관측성

- 마스터가 없으면 충전기 정보 동기화를 건너뛰고 기존 Reject 흐름을 유지한다.
- payload가 없으면 동기화를 건너뛰며 기존 상위 오류 처리에 맡긴다.
- 충전기 ID를 정수로 변환할 수 없으면 오류 로그와 처리 이력을 남기고 응답 흐름을 계속한다.
- 일치하는 `charger` 행이 없으면 경고 로그와 처리 이력을 남긴다.
- MOG DB 조회 또는 저장 중 예외가 발생하면 오류 로그와 처리 이력을 남기고 예외를 핸들러 밖으로 전파하지 않는다.
- 성공 처리 이력에는 갱신 필드와 행 수를 기록한다.
- ICCID 전체 값은 로그나 처리 이력에 남기지 않는다. 식별이 필요하면 정규화된 값의 마지막 4자리만 마스킹하여 기록한다.

## 8. 데이터베이스 조건

`charger.lte_num` 물리 컬럼은 ICCID 길이 20자를 수용해야 한다. 배포 전에 실제 컬럼 길이를 확인한다.

- 20자 이상이면 스키마 변경 없이 사용한다.
- 20자 미만이면 애플리케이션 배포 전에 20자 이상으로 확장한다.

애플리케이션은 `spring.jpa.hibernate.ddl-auto=none`을 사용하므로 필요한 스키마 변경은 별도 DB 마이그레이션으로 수행한다.

## 9. 검증 계획

다음 동작을 자동 테스트 또는 동등한 검증으로 확인한다.

1. 신규 ICCID를 수신하면 동일 충전기의 모든 outlet 행에 저장한다.
2. 앞뒤 공백이 있는 ICCID는 공백을 제거한 값으로 저장한다.
3. 기존 값과 같은 ICCID이면 Repository 저장을 호출하지 않는다.
4. `null`, 빈 문자열 또는 공백 문자열이면 기존 `lte_num`을 지우지 않는다.
5. 기존 ICCID와 다른 유효한 값이면 덮어쓴다.
6. 펌웨어 버전이 없어도 ICCID를 저장한다.
7. ICCID가 없어도 기존 펌웨어 버전 동기화가 동작한다.
8. 일부 outlet만 값이 다르면 변경이 필요한 행만 저장한다.
9. 조회 결과가 없으면 저장하지 않고 BootNotification 응답은 정상적으로 생성한다.
10. MOG Repository가 예외를 던져도 기존 BootNotification 응답은 정상적으로 생성한다.
11. 마스터가 없으면 `charger`를 갱신하지 않고 기존 Reject 응답을 유지한다.

## 10. 완료 기준

- 유효한 ICCID가 `charger.lte_num`에 확정 정책대로 반영된다.
- 동일 충전기의 모든 outlet 행이 일관된 ICCID를 가진다.
- 빈 ICCID가 기존 값을 삭제하지 않는다.
- 불필요한 DB 저장이 발생하지 않는다.
- MOG DB 장애가 BootNotification 프로토콜 응답을 변경하지 않는다.
- 전체 ICCID가 로그에 노출되지 않는다.
- 기존 펌웨어 버전 동기화와 BootNotification 승인·거절 동작에 회귀가 없다.

## 11. 제외 범위

- ICCID로 이동통신사 전화번호 또는 MSISDN을 조회하는 기능
- 과거 BootNotification 데이터의 일괄 보정
- `TB_BOOT_TR.ICCID` 저장 방식 변경
- `v_csms_boot.ICCID` 갱신
- 충전기 마스터 등록 정책 또는 BootNotification 승인·거절 정책 변경
- ICCID 형식에 대한 숫자 전용 강제 검증

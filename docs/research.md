# mdt_ocpp_rest 프로젝트 심층 분석 보고서

작성일: 2026-04-17

---

## 1. 프로젝트 개요

**프로젝트명**: mdt_ocpp_rest (LSITCRestAPIApplication)  
**그룹**: com.bnlsoft  
**버전**: 2.0  
**Java**: 11  
**프레임워크**: Spring Boot 2.7.5  
**포트**: 10005 (기본), 10002 (테스트), 10009 (뉴로모빌리티 전용)

### 역할
이 서비스는 **OCPP 1.6 (Open Charge Point Protocol) REST 어댑터(Adapter)**로, EV 충전기가 연결된 WebSocket 서버와 관제 시스템(CSMS) 사이의 **비즈니스 로직 처리 미들웨어**다.

```
[ EV 충전기 ]
      ↕ WebSocket (OCPP 1.6)
[ WebSocket 서버 (포트 9095) ]
      ↕ REST HTTP 콜백
[ mdt_ocpp_rest (이 서비스) ]  ← 본 프로젝트
      ↕ JPA/MySQL
[ DB: mdt_ms / mog (MySQL 222.239.231.73) ]
      ↕ REST API
[ 외부 시스템: 환경부 ME API, 모던텍 결제 API, 뉴로모빌리티 API ]
```

---

## 2. 기술 스택 및 의존성

| 항목 | 내용 |
|------|------|
| 빌드 | Gradle 7.5.1 |
| 프레임워크 | Spring Boot 2.7.5 |
| ORM | Spring Data JPA (Hibernate, MySQL8Dialect) |
| DB 드라이버 | MySQL Connector/J |
| HTTP 클라이언트 | Spring RestTemplate (3회 자동 재시도) |
| JSON | Gson 2.10, Jackson |
| 컨테이너 | Docker + Jib (Azure Container Registry) |
| CI/CD | Azure Pipelines |
| 기타 | Lombok, Spring Retry, Spring Validation |

---

## 3. 아키텍처 구조

### 3.1 패키지 구조

```
com.bnlsoft.ocpp
├── LSITCRestAPIApplication.java          # 앱 진입점
├── config/                               # 설정
│   ├── MsDatabaseConfig.java             # mdt_ms DB (Primary)
│   ├── MogDatabaseConfig.java            # mog DB (Secondary)
│   ├── OcppWebSocketConfigProperties.java
│   ├── ServerConfig.java
│   └── WebConfig.java
├── central/                              # Central System → 충전기 방향 명령
│   ├── controller/                       # 관제에서 REST로 직접 호출받는 엔드포인트 (16종)
│   └── vo/                               # 요청/응답 VO + 커스텀 DataTransfer 모델
└── rest/
    ├── controller/                       # WebSocket 서버에서 REST 콜백받는 엔드포인트
    ├── service/                          # 핵심 비즈니스 로직
    │   ├── req/                          # 충전기→서버 메시지 핸들러 (10종)
    │   ├── conf/                         # 서버→충전기 응답 핸들러 (19종)
    │   ├── impl/                         # 서비스 구현체
    │   └── sdk/                          # 핸들러 레지스트리 (디스패처)
    ├── mog_database/                     # mog DB (모던텍 앱 DB)
    │   ├── dto/                          # JPA 엔티티 (충전 이력, 결제, 회원 등)
    │   └── repository/                   # Spring Data JPA 레포지토리
    ├── ms_database/                      # mdt_ms DB (CSMS 운영 DB)
    │   ├── dto/                          # JPA 엔티티 (CSMS 운영 테이블)
    │   └── repository/
    ├── me_rest_api/                      # 환경부(ME) API 클라이언트
    ├── kme_service/                      # KME 서비스 (환경부 연동 레거시)
    └── alert_service/                    # 충전기 온라인 상태 갱신

com.ocpp.std.v16                          # OCPP 1.6 표준 메시지 정의
├── req/    (표준 Request 클래스 21종)
├── conf/   (표준 Confirmation 클래스 21종)
└── type/   (표준 타입/열거형)
```

### 3.2 이중 DB 구조

| DataSource | 설정 prefix | 패키지 | 역할 |
|------------|-------------|--------|------|
| **mdt_ms** (Primary) | `spring.ds-ms` | `com.bnlsoft.ocpp.rest.ms_database` | CSMS 운영 DB (충전기 마스터, 운영 이력, 충전 이력, 결제 이력) |
| **mog** (Secondary) | `spring.ds-mog` | `com.bnlsoft.ocpp.rest.mog_database` | 모던텍 앱 DB (회원, RFID 카드, 결제 상태, 차량 상태) |

두 DB 모두 MySQL 222.239.231.73:3306에 위치하며 HikariCP로 관리된다.

---

## 4. 메시지 처리 흐름 (핵심 아키텍처)

### 4.1 충전기 → 서버 방향 (Call / Request)

```
[WebSocket 서버]
  POST /rechgstId/{rechgstId}/rechgrId/{rechgrId}/call/{actionSimpleName}/
       ↓
  OcppCallController.postCall()
       ↓
  OcppReqHandlerRegistry.handleMessage()
    1. OcppAction 매핑 (actionSimpleName → OcppAction enum)
    2. CsmsBoot 마스터 조회 (충전기 마스터)
    3. AlertService.updateChargerOnlineStatus() 호출
    4. WebSocketInitiatedOcppReqHandler 구현체 실행
    5. WebSocketServerRestClient로 응답 전송
       ├── callResult → POST /rechgstId/.../callresult/
       ├── call       → POST /rechgstId/.../call/
       └── callError  → POST /rechgstId/.../callerror/
```

### 4.2 충전기 → 서버 방향 (CallResult / Confirmation)

```
[WebSocket 서버]
  POST /rechgstId/{rechgstId}/rechgrId/{rechgrId}/callresult/{actionSimpleName}/
       ↓
  OcppCallResultController.postCallResult()
       ↓
  OcppResultHandlerRegistry.handleMessage()
    → WebSocketInitiatedOcppConfHandler 구현체 실행
```

### 4.3 서버 → 충전기 방향 (Central System 명령)

```
[관제 시스템 / 앱 서버]
  POST /remotestarttransaction/   (또는 다른 Central 엔드포인트)
       ↓
  CentralXxxController
    1. CsmsBoot 마스터 조회
    2. 이력 저장 (mdt_ms DB)
    3. WebSocketServerRestClient.call() 호출
       → POST http://localhost:9095/rechgstId/.../call/
```

### 4.4 핸들러 자동 등록 메커니즘

```java
// OcppReqHandlerRegistry.initFlows()
applicationContext.getBeansOfType(WebSocketInitiatedOcppReqHandler.class)
  → Spring Bean 자동 수집
  → OcppAction.reqTypeOf(handler.getPayloadType())으로 맵핑
  → handlers = Map<OcppAction, Handler> (불변)
```

요청이 들어오면 `actionSimpleName`으로 `OcppAction` 열거형을 찾고, 그에 맞는 핸들러를 즉시 실행한다. 새 핸들러 추가 시 클래스에 `@Service`만 붙이면 자동 등록된다.

---

## 5. OCPP 메시지 핸들러 상세

### 5.1 충전기→서버 Request 핸들러 (10종)

| 핸들러 | OCPP Action | 주요 처리 내용 |
|--------|-------------|----------------|
| `BootNotificationRequestHandler` | BootNotification | 충전기 마스터 조회, 부팅 이력(TB_BOOT_TR) 저장, 펌웨어 버전 업데이트, FullRechgAmt 설정, 로컬 인증 리스트(RFID) 전송 |
| `AuthorizeRequestHandler` | Authorize | 사용자 유형별 인증(RFID/모바일/신용카드/환경부), TB_AUTH_TR/h_certify 저장, 환경부 글로벌 인증(ME API) |
| `StartTranscationRequestHandler` | StartTransaction | 트랜잭션 ID 발급, 인증키 생성·저장(h_certify, oper_rechgr_status), tb_car_status 갱신(뉴로), starttr_tr 저장 |
| `StopTransactionRequestHandler` | StopTransaction | 충전 이력(oper_rechg_hist/h_charge_start/h_charge_complete) 저장, 결제 정산(부분취소/후불결제/환경부 이력 전송) |
| `StatusNotificationRequestHandler` | StatusNotification | 충전기 상태 이력(oper_rechgr_status/hist/h_charger_info) 저장, 환경부 상태 전송 |
| `MeterValuesRequestHandler` | MeterValues | 현재 처리 없음, 빈 응답만 반환 |
| `DataTransferRequestHandler` | DataTransfer | messageId에 따라 서브 서비스로 디스패치 (아래 참고) |
| `HeartbeatRequestHandler` | Heartbeat | 현재 시간 응답만 반환 |
| `DiagnosticsStatusNotificationRequestHandler` | DiagnosticsStatusNotification | 이력 저장 |
| `FirmwareStatusNotificationRequestHandler` | FirmwareStatusNotification | 이력 저장 |

### 5.2 DataTransfer 서브 메시지 처리 (DefaultChargerInitiatedDataTransferService)

| messageId | 처리 내용 |
|-----------|-----------|
| `MeterValues` | 실시간 충전 데이터 저장(oper_rechgng_hist, h_charge_inprogress) |
| `unitprice.req` | 시간대/계절별 충전 단가 조회 후 응답 (법인/회원/비회원 구분) |
| `changemode.req` | 충전 모드 변경 이력 저장(oper_rechg_mod_hist) |
| `statusnoti` | SP_STATUS_MODE_REG 프로시저 호출 |
| `payment` | 단말기 결제 이력 저장(oper_stlm_hist, h_payment) |
| `appQRCodePayment.req` | QR 결제 (미구현, Rejected 응답) |
| `chargingAlarm` | 충전 시작/완료 알림톡 발송(모던텍 REST API 호출) |
| `Authorize` | 로밍 단가 또는 멤버십 단가 조회 후 응답 |
| `qrStatus.req` | QR 상태 (미구현, Accepted 응답) |

### 5.3 Central System → 충전기 명령 엔드포인트 (16종)

| 엔드포인트 | 경로 |
|-----------|------|
| RemoteStartTransaction | POST /remotestarttransaction/ |
| RemoteStopTransaction | POST /remotestoptransaction/ |
| Reset | POST /reset/ |
| ChangeAvailability | POST /changeavailability/ |
| ChangeConfiguration | POST /changeconfiguration/ |
| ClearCache | POST /clearcache/ |
| DataTransfer | POST /datatransfer/ |
| GetConfiguration | POST /getconfiguration/ |
| GetDiagnostics | POST /getdiagnostics/ |
| TriggerMessage | POST /triggermessage/ |
| UpdateFirmware | POST /updatefirmware/ |
| SetChargingProfile | POST /setchargingprofile/ |
| ClearChargingProfile | POST /clearchargingprofile/ |
| GetCompositeSchedule | POST /getcompositeschedule/ |
| ReserveNow | POST /reservenow/ |
| CancelReservation | POST /cancelreservation/ |

---

## 6. 사용자 유형 (UserType) 및 인증 체계

IdTag의 **첫 글자**로 사용자 유형을 식별한다:

| 코드 | 유형 | 처리 방식 |
|------|------|-----------|
| `C` | 법인 RFID 카드 | tb_rfid_card + tb_car 테이블 조회, 차량번호 기반 인증 |
| `M` | 모바일(멤버십) 회원 | TokenID 기반, tb_users 테이블 조회, 이메일/폰 사용 |
| `N` | 비회원 신용카드 | 인증 없이 Accepted, 단말기 결제 기반 |
| `K` | 환경부(로밍) 회원카드 | 1차: tb_user_auth 로컬 조회, 2차: ME API 글로벌 조회 |

---

## 7. 결제 정산 로직 (StopTransaction 기준)

```
StopTransaction 수신
  │
  ├── C 유형 (법인): 정산 없음
  │
  ├── M 유형 (모바일):
  │     ├── 뉴로모빌리티 충전소 → 후불결제 API 호출
  │     │   https://restapi.moderntec.kr/v1/nuro/payment/
  │     └── 모던보이 충전소 → 부분취소 API 호출
  │         https://restapi.moderntec.kr/v1/card-cancel-repay/
  │
  ├── N 유형 (비회원): 단말기 선결제 기반이므로 추가 정산 없음
  │
  └── K 유형 (환경부):
        ├── 등록된 신용카드(tokenId 존재) + 뉴로 충전소 → 후불결제
        └── 타사 로밍카드 + emSID 존재 → 환경부 충전이력 전송
            http://222.239.231.72:30000/me/send/trade
```

**충전금액 계산 로직**:
- 실충전금액 = `OperRechgngHist.totalRechgAmt(amtTargets)` (MeterValues 누적)
- 선결제금액 < 실충전금액이면 → 선결제금액으로 cap
- 최종 결제금액 = min(선결제금액, 실충전금액)

---

## 8. 핵심 데이터 모델

### 8.1 mdt_ms DB 주요 테이블

| 테이블 (엔티티) | 역할 |
|-----------------|------|
| `v_csms_boot` (CsmsBoot) | 충전기 마스터 (PK: corpID + rechgstID + rechgrID) |
| `tb_starttr_tr` (StarttrTR) | 충전 트랜잭션 시작 이력 |
| `tb_auth_tr` (AuthTR) | 인증 이력 |
| `tb_boot_tr` (BootTR) | 부팅 이력 |
| `oper_rechg_hist` (OperRechgHist) | 충전 완료 이력 |
| `oper_rechgng_hist` (OperRechgngHist) | 실시간 충전 이력 (MeterValues) |
| `oper_stlm_hist` (OperStlmHist) | 결제 이력 |
| `oper_rechgr_status` (OperRechgrStatus) | 충전기 상태 (현재 상태 저장) |
| `oper_rechgr_status_hist` (OperRechgrStatusHist) | 충전기 상태 변경 이력 |
| `oper_brr_hist` (OperBrrHist) | 운영 장애 이력 |
| `oper_rmt_start_hist` (OperRmtStartHist) | 원격 충전 시작 이력 |
| `v_csms_cert` (CsmsCert) | 인증 마스터 |
| `v_csms_upc` (CsmsUpc) | 단가 마스터 (레거시) |

### 8.2 mog DB 주요 테이블

| 테이블 (엔티티) | 역할 |
|-----------------|------|
| `tb_rfid_card` (TbRfidCard) | RFID 카드 정보 (법인회원) |
| `tb_car` (TbCar) | 차량 정보 |
| `tb_car_status` (TbCarStatus) | 차량/충전 상태 (뉴로모빌리티용) |
| `tb_users` (TbUsers) | 앱 회원 (tokenId, email, phone) |
| `tb_membership_card` (TbMembershipCard) | 회원 카드 (K 유형 멤버십) |
| `tb_payment_approve` (TbPaymentApprove) | 결제 승인 내역 |
| `tb_payment_status` (TbPaymentStatus) | 결제 상태 (미결제 여부) |
| `tb_user_auth` (TbUserAuth) | 환경부 로밍 회원 인증 |
| `h_certify` (HCertify) | 인증 이력 |
| `h_charge_start` (HChargeStart) | 충전 시작 이력 |
| `h_charge_inprogress` (HChargeInprogress) | 충전 중 이력 |
| `h_charge_complete` (HChargeComplete) | 충전 완료 이력 |
| `h_payment` (HPayment) | 결제 이력 |
| `h_charger_info` (HChargerInfo) | 충전기 상태 이력 |
| `charge_station` (ChargeStation) | 충전소 마스터 |
| `charger` (Charger) | 충전기 정보 (충전기 타입, 용량, 단가 UID) |
| `tb_unit_price` / `tb_unit_price_detail` | 법인 충전 단가 |
| `unit_price` / `unit_price_detail` | 일반 충전 단가 |
| `tb_roaming_price` / `tb_roaming_date` | 로밍 단가 |
| `tb_charger_online_status` | 충전기 온라인 상태 |

---

## 9. 인증키(CertifyKey) 관리 메커니즘

`HandlerUtility.certKeyDictionary`는 **인메모리 HashMap**으로 다음 규칙으로 관리된다:

```
키: rechgstID + rechgrID + connectorId (예: "STA001011")
값: 30자리 랜덤 문자열 (CertKeyGenerator)
```

- **생성**: StartTransaction 또는 Authorize 시점에 생성
- **사용**: MeterValues, payment, h_charge_start, h_charge_complete에 삽입
- **복구**: BootNotification 또는 DT.MeterValues 시 `oper_rechgr_status.certKey`에서 복원
- **삭제**: StopTransaction 완료 시 제거

> **주의**: 서버 재시작 시 휘발되는 구조이나, BootNotification 핸들러에서 DB에 저장된 `certKey`로 복구하는 로직이 있음.

---

## 10. 뉴로모빌리티(Nuro) 특화 처리

포트 `10009` (또는 테스트 `10002`)에서만 활성화되는 로직:

1. **StartTransaction**: tb_car_status에 충전 중 상태 저장 (중복 방지 로직 포함)
2. **chargingAlarm (msgType=1)**: 충전 승인 알림톡 발송
3. **chargingAlarm (msgType=3)**: 충전 완료 알림톡 발송
4. **StopTransaction (M 유형)**: 후불결제 API 호출
5. **StopTransaction (K 유형)**: 등록된 신용카드 후불결제 또는 타사 로밍카드 환경부 이력 전송

NuroService는 `chargeStationRepository.countNuroStationByStationId(chargeBox, "뉴로모빌리티")`로 충전소 소속사를 확인한다.

---

## 11. 외부 API 연동

### 11.1 환경부(ME) REST API
- **Base URL**: `http://222.239.231.72:30000/me/send`
- `POST /auth` → 환경부 회원카드 인증
- `POST /status` → 충전기 상태 전송
- `POST /trade` → 충전 이력 전송 (로밍 충전 완료 시)

### 11.2 모던텍 결제 REST API
- **테스트**: `http://restapi.moderntec.kr:8089`
- **운영**: `https://restapi.moderntec.kr`
- `POST /v1/nuro/payment/` → 뉴로 후불결제
- `POST /v1/card-cancel-repay/` → 모던보이 부분취소
- `POST /v1/approval-message` → 충전 승인 알림톡
- `POST /v1/complete-message` → 충전 완료 알림톡

모든 모던텍 API 호출에 `Authorization: 1234qwer` 헤더가 포함된다.

---

## 12. 트랜잭션 ID 관리

`TransactionIdManager`는 `Semaphore(1, true)`(공정 세마포어)를 사용해 동시 요청에서의 트랜잭션 ID 중복을 방지한다:

```java
// 로직: DB에서 최근 tranId를 조회하고 +1
starttrTRRepository.findFirstByRechgstIDAndRechgrIDOrderByTranIdDesc(...).getTranId() + 1
```

---

## 13. WebSocket 서버 연동

`OcppWebSocketConfigProperties`는 `application.yml`의 설정을 읽어 WebSocket 서버 URL을 구성한다:

```yaml
ocpp:
  websocketserver:
    host: localhost
    port: 9095
    secured: false
```

`DefaultWebSocketServerRestClient`는 세 가지 REST 메서드를 제공한다:
- `call()`: CS → CP 방향 명령 (`/rechgstId/.../call/`)
- `callResult()`: 응답 전송 (`/rechgstId/.../callresult/`)
- `callError()`: 에러 응답 (`/rechgstId/.../callerror/`)

`RestTemplate`에는 3회 자동 재시도 인터셉터가 적용되어 있다.

---

## 14. 설정 및 배포

### 14.1 CORS 허용 출처
- `https://localhost`
- `http://localhost:9090`
- `https://csms.moderntec.kr`
- `http://csms.moderntec.kr:9090`

### 14.2 로깅
- 루트 레벨: INFO
- SDK 레벨 (`com.bnlsoft.ocpp.rest.service.sdk`): DEBUG
- 로그 파일: `logs/rest.log`
- Hibernate SQL 로그: ERROR (운영 환경)

### 14.3 Docker/Azure 배포
- 이미지: `acrlselkcevcs.azurecr.io/rest:latest`
- JVM: `-Xms128m -Xmx128m`
- CI: Azure Pipelines (`azure-pipelines.yml`)

---

## 15. 주요 패턴 및 설계 결정

### 15.1 핸들러 레지스트리 패턴
Spring ApplicationContext에서 인터페이스 구현체를 자동 수집하여 Map으로 관리. 새 액션 추가 시 클래스 하나만 추가하면 자동 등록되는 확장 용이한 구조.

### 15.2 ReqHandleInfo / ResultHandleInfo DTO
단일 요청 처리 과정의 모든 상태(입력, 출력, 진행 이력, 오류, 마스터 데이터)를 담는 컨텍스트 객체로, 핸들러 간 상태 전달에 사용.

### 15.3 인증키 딕셔너리 (인메모리)
충전 세션 동안 유효한 CertifyKey를 메모리에서 관리. 재시작 시 BootNotification으로 복구되나, 다중 인스턴스 환경에서는 공유되지 않는 단점이 있다.

### 15.4 포트 기반 분기
동일한 코드베이스에서 `server.port` 값으로 뉴로모빌리티 전용 로직을 분기. 유연하지만 향후 별도 설정 플래그로 분리하는 것이 유지보수에 유리하다.

---

## 16. OCPP 메시지별 응답 유형 (Response Types)

### 16.1 CP → CS Request 핸들러 응답 (충전기 → 서버)

충전기가 서버에 Call 메시지를 보내면, 서버는 CallResult로 Confirmation을 응답한다.

#### BootNotification

| 조건 | 응답 클래스 | 주요 필드 |
|------|-------------|-----------|
| 충전기 마스터(CsmsBoot) 존재 | `BootNotificationConfirmation` | `status=Accepted`, `currentTime`, `interval` |
| 충전기 마스터 없음 (미등록) | `BootNotificationConfirmation` | `status=Rejected`, `currentTime`, `interval` |

**추가 동작 (응답 직후 CS→CP Call 전송):**
1. `ChangeConfiguration(key=FullRechgAmt)` — 선결제 금액 설정
2. `ChangeConfiguration(key=LocalAuthorizeOffline, value=true)` — RFID 카드 리스트가 있을 때만
3. `SendLocalList(updateType=Full)` — 법인 RFID 카드 목록 전송 (카드 리스트가 있을 때만)

---

#### Authorize

| 사용자 유형 | 응답 status | 비고 |
|-------------|-------------|------|
| **C** (법인 RFID) | `Accepted` | RFID 카드 + 차량 정보가 DB에 있을 때 |
| **C** (법인 RFID) | `Invalid` | RFID 카드 미존재 또는 차량 미연결 |
| **M** (모바일 회원) | `Accepted` | tb_users 또는 tb_nuro_users 존재 시 |
| **M** (모바일 회원) | `Invalid` | 미등록 회원 |
| **N** (비회원 신용카드) | `Accepted` | 무조건 허용 |
| **K** (환경부 로밍) | `Accepted` | 로밍 협약 유효 (tb_member_roaming_date 검증 통과) |
| **K** — 모던텍 멤버십 카드 | `Accepted` or `Blocked` | tb_membership_card 조회 후 tb_payment_status의 미결제 이력으로 판단 |
| **K** | `Invalid` | 환경부 로컬/글로벌 인증 실패 |

응답 클래스: `AuthorizeConfirmation`  
주요 필드: `idTagInfo.status`, `idTagInfo.parentIdTag` (C 유형은 차량번호, 나머지는 idTag 그대로)

---

#### StartTransaction

| 사용자 유형 | 응답 status | transactionId |
|-------------|-------------|---------------|
| **C** (법인) — 차량 정보 있음 | `Accepted` | 신규 발급 (DB max+1) |
| **C** (법인) — 차량 정보 없음 | `Invalid` | 신규 발급 |
| **M / N / K** | `Accepted` | 신규 발급 |

응답 클래스: `StartTransactionConfirmation`  
주요 필드: `idTagInfo.status`, `idTagInfo.parentIdTag`, `transactionId`

---

#### StopTransaction

항상 빈 응답 반환 (status 필드 없음).

| 조건 | 응답 클래스 | 비고 |
|------|-------------|------|
| 항상 | `StopTransactionConfirmation` | 필드 없음, 항상 성공 응답 |

---

#### StatusNotification

| 조건 | 응답 클래스 | 비고 |
|------|-------------|------|
| 항상 | `StatusNotificationConfirmation` | 필드 없음 (empty response) |

---

#### MeterValues (표준 OCPP MeterValues)

| 조건 | 응답 클래스 | 비고 |
|------|-------------|------|
| 항상 | `MeterValuesConfirmation` | 처리 없음, empty response만 반환 |

> 실제 미터값 처리는 `DataTransfer(messageId=MeterValues)`로 별도 처리.

---

#### Heartbeat

| 조건 | 응답 클래스 | 주요 필드 |
|------|-------------|-----------|
| 항상 | `HeartbeatConfirmation` | `currentTime` (서버 현재 시각) |

---

#### DiagnosticsStatusNotification

| 조건 | 응답 클래스 | 비고 |
|------|-------------|------|
| 항상 | `DiagnosticsStatusNotificationConfirmation` | 처리 없음, empty response |

---

#### FirmwareStatusNotification

| 조건 | 응답 클래스 | 비고 |
|------|-------------|------|
| 항상 | `FirmwareStatusNotificationConfirmation` | oper_rechgr_status, oper_rechgr_status_hist 이력 저장 후 empty response |

---

#### DataTransfer (서브 messageId별 응답)

응답 클래스는 모두 `DataTransferConfirmation` (필드: `status`, `data`)

| messageId | status | data 내용 | 비고 |
|-----------|--------|-----------|------|
| `MeterValues` | `Accepted` | `{}` | oper_rechgng_hist, h_charge_inprogress 저장 |
| `unitprice.req` | `Accepted` | `[{UserTypeCd, RechgType, UnitPrice, CrtrUnitPrice}, ...]` | 법인/회원/비회원 단가 목록 반환 |
| `changemode.req` | `Accepted` | `{}` | oper_rechg_mod_hist 저장 |
| `statusnoti` | `Accepted` / `Rejected` | SP 호출 결과 JSON or `{}` | SP_STATUS_MODE_REG 프로시저 결과에 따라 결정 |
| `payment` | `Accepted` | `{}` | oper_stlm_hist, h_payment 저장 |
| `appQRCodePayment.req` | `Rejected` | `{"qrdata":"not_implementated_yet"}` | 미구현 |
| `chargingAlarm` | `Accepted` | `{}` | 알림톡 REST API 호출 (모던텍), 타사 로밍카드 시 즉시 Accepted 반환 |
| `Authorize` | `Accepted` | `{corporationName, roamingPrice, enableRoaming[, cardStatus]}` | 단가 조회 성공 시 |
| `Authorize` | `Rejected` | `{}` | 단가 조회 실패 시 |
| `qrStatus.req` | `Accepted` | `{}` | 미구현, 항상 Accepted |

---

### 16.2 CS → CP Confirmation 수신 처리 (서버 명령 → 충전기 응답)

서버가 충전기에 Call 명령을 보내면, 충전기가 CallResult로 응답하고 서버의 Confirmation 핸들러가 처리한다.

| 명령 (CS→CP) | Confirmation 클래스 | 수신 후 처리 | 저장 테이블 |
|-------------|--------------------|--------------|-----------| 
| `RemoteStartTransaction` | `RemoteStartTransactionConfirmation` | `status` 값 저장 | `oper_rmt_start_hist.rcptnStatus` |
| `RemoteStopTransaction` | `RemoteStopTransactionConfirmation` | `status` 값 저장 | `oper_rmt_end_hist.rcptnStatus` |
| `Reset` | `ResetConfirmation` | 이력 갱신 | `oper_rmt_cntr_hist.cntrlRslt` |
| `ChangeAvailability` | `ChangeAvailabilityConfirmation` | 이력 갱신 | `oper_rmt_cntr_hist.cntrlRslt` |
| `ChangeConfiguration` | `ChangeConfigurationConfirmationHandler` | 처리 없음 (로깅만) | — |
| `ClearCache` | `ClearCacheConfirmationHandler` | 처리 없음 | — |
| `DataTransfer` | `DataTransferConfirmationHandler` | 처리 없음 | — |
| `GetConfiguration` | `GetConfigurationConfirmationHandler` | 처리 없음 | — |
| `GetDiagnostics` | `GetDiagnosticsConfirmationHandler` | 처리 없음 | — |
| `TriggerMessage` | `TriggerMessageConfirmationHandler` | 처리 없음 | — |
| `UpdateFirmware` | `UpdateFirmwareConfirmationHandler` | 처리 없음 | — |
| `SetChargingProfile` | `SetChargningProfileConfirmationHandler` | 처리 없음 | — |
| `ClearChargingProfile` | `ClearChargingProfileConfirmationHandler` | 처리 없음 | — |
| `GetCompositeSchedule` | `GetCompositeScheduleConfirmationHandler` | 처리 없음 | — |
| `ReserveNow` | `ReserveNowConfirmationHandler` | 처리 없음 | — |
| `CancelReservation` | `CancelReservationConfirmationHandler` | 처리 없음 | — |
| `SendLocalList` | `SendLocalListConfirmationHandler` | 처리 없음 | — |
| `GetLocalListVersion` | `GetLocalListVersionConfirmationHandler` | 처리 없음 | — |
| `UnlockConnector` | `UnlockConnectorConfirmationHandler` | 처리 없음 | — |

> "처리 없음" 핸들러는 등록되어 있으나 비즈니스 로직 없이 수신 로깅만 수행한다.

---

## 17. 알려진 이슈 및 TODO

1. **`MeterValuesRequestHandler`**: 처리 없이 빈 응답만 반환 (실제 표준 MeterValues는 DataTransfer.MeterValues로 별도 처리)
2. **`appQRCodePayment.req`**: `qrData = "not_implementated_yet"`, Rejected 응답으로 미구현
3. **`qrStatus.req`**: 로직 미구현, Accepted 응답만 반환
4. **`HandlerUtility.chargetType`**: 싱글톤 빈 내 인스턴스 변수로, 동시 요청 시 레이스 컨디션 가능성 있음
5. **하드코딩된 API 키**: `Authorization: 1234qwer` 및 DB 패스워드가 코드/설정에 노출
6. **DB 비밀번호**: `application.yml`에 평문 노출 (`Modern1860@`)
7. **주석 처리된 코드**: 여러 핸들러에 미사용 코드 블록이 대량 존재 (이력 정리 필요)
8. **StopTransaction**: `payload.getTransactionData()[0].getSampledValue()[1].getValue()`에서 NPE 가능성 있음 (배열 길이 미검증)

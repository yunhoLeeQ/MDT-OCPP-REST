# 급속 충전기 QR 충전 불가 버그 분석 및 수정

- **날짜**: 2026-06-11
- **대상 충전소**: NUROM041 (급속 chargePoint 01, 02)
- **수정 파일**: `CentralDataTransferController.java`

---

## 1. 증상

- 뉴로모빌리티 앱에서 QR 코드 스캔 후 급속 충전기(NUROM041 chargePoint 01, 02)에서 충전이 시작되지 않음
- 완속 충전기(chargePoint 03~18)는 동일한 앱 플로우로 정상 동작
- 급속 충전기는 qrStatus(Accepted) 수신 후 결국 물리 카드 태깅으로 폴백

---

## 2. 원인 분석

### 2.1 OCPP 메시지 플로우 비교

**완속 충전기 (정상):**
```
앱 → 서버: POST /datatransfer/qrStatus/ {status: Accepted}
서버 → 충전기: DataTransfer(messageId="qrStatus", status=Accepted)
충전기 → 서버: StatusNotification(status=Preparing)  ← 자동 전송
서버: tb_car_status.carStatus = "도킹성공" 업데이트
뉴로앱 polling: "준비완료" → "도킹성공" 감지
뉴로앱: POST /remotestarttransaction/ 호출
서버 → 충전기: RemoteStartTransaction
충전기: 충전 시작
```

**급속 충전기 (버그):**
```
앱 → 서버: POST /datatransfer/qrStatus/ {status: Accepted}
서버 → 충전기: DataTransfer(messageId="qrStatus", status=Accepted)
(충전기: StatusNotification 없음 — RemoteStartTransaction 대기 중)
뉴로앱 polling: tb_car_status 변화 없음 → 트리거 없음
충전기: 타임아웃 → 카드 태깅 폴백
```

### 2.2 핵심 차이

| 구분 | 완속 (AC) | 급속 (DC) |
|---|---|---|
| QR 수신 후 동작 | StatusNotification(Preparing) 자동 전송 | 전송 없음 (RemoteStartTransaction 대기) |
| tb_car_status 변화 | "도킹성공" 자동 업데이트됨 | "준비완료" 유지 |
| 뉴로앱 remoteStart 트리거 | O | X |

### 2.3 뉴로앱 트리거 메커니즘

- 뉴로앱 `ChargerStatusService`가 `tb_car_status.carStatus`를 ~300ms 간격으로 polling
- carStatus가 `"준비완료"` → `"도킹성공"` 으로 바뀌면 `ChargerStatusController.remoteStartTransaction` 호출
- 서버의 `StatusNotificationRequestHandler`가 충전기 StatusNotification(Preparing) 수신 시 `tb_car_status.carStatus = "도킹성공"` 업데이트
- 급속 충전기는 StatusNotification(Preparing)을 보내지 않으므로 이 업데이트가 발생하지 않음 → deadlock

### 2.4 로그 증거

```
# 급속 실패 케이스 (NUROM041 chargePoint=01)
19:30:44 NuroService - responseQrStatus: {rechgrId:"01", status:"Accepted"}
← 이후 15분간 remoteStartTransaction 로그 없음

# 완속 성공 케이스 (NUROM041 chargePoint=03)
08:17:11 NuroService - responseQrStatus: {rechgrId:"03", status:"Accepted"}
08:17:13 ChargerStatusController - remoteStartTransaction (703ms 후 자동 트리거)
```

---

## 3. 수정 내용

### 파일: `CentralDataTransferController.java`

`qrStatus()` 엔드포인트에서 충전기가 Accepted 응답 후, `tb_car_status.carStatus`가 "준비완료"인 경우 "도킹성공"으로 직접 업데이트.

```java
// qrStatus Accepted 수신 시
if (data.getStatus() == DataTransferStatus.Accepted
        && qrResponse.getStatusCode().is2xxSuccessful()) {
    TbCarStatus tbCarStatus = tbCarStatusRepository
            .findByChargeBoxIdAndChargePointIdAndConnectorId(
                    data.getRechgstId(), data.getRechgrId(), data.getConnectorId())
            .orElse(null);
    if (tbCarStatus != null && "준비완료".equals(tbCarStatus.getCarStatus())) {
        tbCarStatus.setCarStatus("도킹성공");
        tbCarStatusRepository.save(tbCarStatus);
    }
}
```

### 수정 후 급속 플로우:

```
서버 → 충전기: DataTransfer(qrStatus, Accepted)
충전기 → 서버: CALLRESULT Accepted
서버: tb_car_status.carStatus = "도킹성공" 직접 업데이트
뉴로앱 polling: "준비완료" → "도킹성공" 감지 (기존 메커니즘)
뉴로앱: remoteStartTransaction 호출
서버 → 충전기: RemoteStartTransaction
충전기: 충전 시작
```

---

## 4. 시나리오별 영향 검증

| 상황 | carStatus 초기값 | 조건 | 동작 |
|---|---|---|---|
| 완속 (차량 기연결, 이미 "도킹성공") | `도킹성공` | false | 업데이트 안 함 — 기존 흐름 유지 |
| 완속 (race condition, StatusNotification 미처리) | `준비완료` | true | `도킹성공` 업데이트 — StatusNotification과 동일 결과 |
| 급속 | `준비완료` | true | `도킹성공` 업데이트 → 뉴로앱 remoteStart 트리거 |
| 이미 충전 중 | `충전중` | false | 업데이트 안 함 — 중복 트리거 방지 |

---

## 5. 관련 코드 위치

| 파일 | 역할 |
|---|---|
| `CentralDataTransferController.java` | qrStatus REST API 엔드포인트, 이번 수정 위치 |
| `StatusNotificationRequestHandler.java` | 충전기 StatusNotification 수신 시 tb_car_status 업데이트 (완속의 기존 트리거) |
| `TbCarStatusRepository.java` | tb_car_status 조회/업데이트 |
| `DefaultChargerInitiatedDataTransferService.java` | 충전기 → 서버 DataTransfer 처리 (qrStatus.req) |

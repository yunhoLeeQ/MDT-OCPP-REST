# 완속충전기 RemoteStartTransaction 미발송 회귀 분석 및 수정

- **발생일**: 2026-06-17
- **원인**: 2026-06-16 배포한 급속충전기 qrStatus fix의 즉시 "도킹성공" 업데이트가 완속충전기 트리거를 깨뜨림
- **영향 충전기**: StatusNotification(Preparing)을 qrStatus 이후 자동 전송하는 모든 충전기
- **확인 케이스**: NUROM3-05 (18:23:31), NUROM020-05 (18:33:18)
- **수정 파일**: `CentralDataTransferController.java`

---

## 1. 배경 — 전일 배포 fix 내용

`fix-qrstatus-dc-charger-remotestart.report.md` 참조.

**요약**: 급속충전기는 qrStatus DataTransfer 수신 후 StatusNotification(Preparing)을 보내지 않아 `tb_car_status.carStatus`가 "도킹성공"으로 바뀌지 않음 → Nuro 앱 remoteStart 트리거 실패. 해결책으로 qrStatus API 내에서 carStatus가 "준비완료"이면 "도킹성공"으로 즉시 업데이트하는 코드를 추가.

```java
// 2026-06-16 배포 코드 (문제의 출발점)
if (tbCarStatus != null && "준비완료".equals(tbCarStatus.getCarStatus())) {
    tbCarStatus.setCarStatus("도킹성공");
    tbCarStatusRepository.save(tbCarStatus);
}
```

---

## 2. 증상

2026-06-17, 완속충전기(OASIS 7kW 등 StatusNotification(Preparing)을 전송하는 충전기)에서 QR 인증 후 RemoteStartTransaction이 충전기에 전달되지 않음.

- 급속충전기: 정상 (전일 fix 효과 유지)
- 완속충전기 일부: RemoteStart 미발송 → 충전 불가

---

## 3. 원인 분석

### 3.1 Nuro 앱 RemoteStart 트리거 메커니즘

Nuro 앱 `ChargerStatusService`는 `tb_car_status.carStatus` 변화를 감지해 RemoteStart를 트리거한다.

**핵심**: 트리거 조건은 **"준비완료" → "도킹성공" 상태 변경 이벤트**이다. 이미 "도킹성공"인 상태에서 동일값이 재저장되면 변경 이벤트가 발생하지 않는다.

### 3.2 완속충전기의 "도킹성공" 설정 경로

`StatusNotificationRequestHandler.java:103-122`:

```java
private String getCarStatus(ChargePointStatus status) {
    switch (status) {
        case Preparing: return "도킹성공";   // ← Preparing = 도킹성공
        case Charging:  return "충전중";
        case Finishing: return "충전완료";
        default:        return "";
    }
}
```

완속충전기는 qrStatus DataTransfer를 받은 뒤 1~3초 내에 `StatusNotification(Preparing)`을 서버로 전송하고, `StatusNotificationRequestHandler`가 이를 받아 `tb_car_status.carStatus = "도킹성공"`으로 업데이트한다. 이 **변경 이벤트**가 Nuro 앱 RemoteStart의 실제 트리거였다.

### 3.3 회귀 발생 타이밍 (로그 증거)

**NUROM3-05 케이스 (rest.log.2026-06-17.26, 18:23 기준)**:

```
18:23:31.718  qrStatus API 요청 수신 (rechgstId=NUROM3, rechgrId=05, connectorId=1)
18:23:31.731  qrStatus DataTransfer → 충전기 전송 완료 (HTTP 200)
18:23:31.738  ★ "도킧성공" 즉시 업데이트 (전일 fix 코드 실행) ← 문제 지점
              Nuro 앱 API 응답 반환
              
18:23:33.069  충전기: StatusNotification(Preparing) 도착 (2.3초 후)
18:23:33.xxx  StatusNotificationRequestHandler: "도킹성공" 재저장 시도
              → 이미 "도킹성공" (값 동일) → 상태 변경 이벤트 없음
              
              RemoteStartTransaction: 영구 미발송
```

### 3.4 회귀 인과관계 요약

```
[전일 fix 이후 완속충전기 흐름]

Nuro 앱 백엔드: tb_car_status.carStatus = "준비완료" 설정
  ↓
Nuro 앱: POST /datatransfer/qrStatus/ 호출
  ↓
qrStatus 핸들러: "준비완료" 감지 → 즉시 "도킹성공" 저장  ← 전일 fix
  ↓ (API 응답 반환)
  ↓ (1~3초 후)
충전기: StatusNotification(Preparing) 전송
  ↓
StatusNotificationRequestHandler: "도킹성공" 재저장 (동일값)
  ↓
Nuro 앱: 상태 변경 없음 → RemoteStart 트리거 없음 → 충전 불가
```

### 3.5 정상 케이스와의 비교

완속충전기 중 일부(NUROM041-03, NUROM043-02 등)는 회귀가 발생하지 않았다. 이는 케이블 연결이 QR 스캔 **이전**에 이루어진 경우로, 타임라인이 다르다:

```
[정상 완속 케이스 - 케이블 먼저 연결]

충전기: StatusNotification(Preparing) 전송 (케이블 연결 시)
  → tb_car_status.carStatus = "도킹성공" (StatusNotification 경로)
Nuro 앱: tb_car_status = "준비완료" 설정 (qrStatus 직전)
  → 이미 "도킹성공"이므로 덮어쓰기 없음? 또는
  → "준비완료"로 설정되어도 qrStatus 도달 전 StatusNotification이 처리됨
Nuro 앱: POST /datatransfer/qrStatus/
qrStatus 핸들러: carStatus = "도킹성공" (이미 변경됨) → fix 미실행
→ 문제 없음
```

회귀가 발생한 케이스(NUROM3-05, NUROM020-05)는 QR 스캔 → 케이블 연결 순서로, qrStatus 시점에 충전기가 아직 Available 상태.

---

## 4. 수정 내용

### 4.1 접근: 즉시 업데이트 → 5초 지연 후 조건부 업데이트

qrStatus 수신 직후 "도킹성공"을 즉시 설정하는 대신, **5초 후 "준비완료" 유지 여부를 확인**한 뒤 설정.

- 5초 내에 StatusNotification(Preparing)이 도착한 충전기 → 이미 "도킹성공" → 지연 코드 skip
- 5초 내에 StatusNotification(Preparing)이 오지 않는 충전기 → "준비완료" 유지 → 지연 코드가 "도킹성공" 설정

### 4.2 수정 코드 (`CentralDataTransferController.java`)

```java
private static final ScheduledExecutorService DOCKING_STATUS_SCHEDULER =
        Executors.newScheduledThreadPool(4);

// qrStatus() 내부
if (data.getStatus() == DataTransferStatus.Accepted
        && qrResponse.getStatusCode().is2xxSuccessful()) {
    final String rechgstId = data.getRechgstId();
    final String rechgrId  = data.getRechgrId();
    final String connectorId = data.getConnectorId();
    DOCKING_STATUS_SCHEDULER.schedule(() -> {
        try {
            TbCarStatus tbCarStatus = tbCarStatusRepository
                    .findByChargeBoxIdAndChargePointIdAndConnectorId(rechgstId, rechgrId, connectorId)
                    .orElse(null);
            if (tbCarStatus != null && "준비완료".equals(tbCarStatus.getCarStatus())) {
                // 5초 후에도 "준비완료" → StatusNotification(Preparing) 미수신 = 급속 계열 충전기
                tbCarStatus.setCarStatus("도킹성공");
                tbCarStatusRepository.save(tbCarStatus);
                log.info("qrStatus 급속 대응(5초 후) - tb_car_status 도킹성공 업데이트: ...");
            }
            // "도킹성공" 이미 설정됨 → StatusNotification이 정상 처리 → skip
        } catch (Exception e) {
            log.error("qrStatus 급속 대응 지연 업데이트 오류: ...", e);
        }
    }, 5, TimeUnit.SECONDS);
}
```

---

## 5. 시나리오별 동작 검증

| 충전기 유형 | qrStatus 후 동작 | 지연 5초 후 상태 | 결과 |
|------------|----------------|----------------|------|
| StatusNotification(Preparing) **미전송** (급속 계열) | carStatus = "준비완료" 유지 | "준비완료" | 지연 코드 → "도킧성공" 설정 → Nuro 앱 감지 → RemoteStart ✓ |
| StatusNotification(Preparing) **전송** (완속, 통상 1~3초) | 1~3초 후 "도킹성공"으로 변경 | "도킹성공" | 지연 코드 skip → 회귀 없음 ✓ |
| 케이블 먼저 연결 (StatusNotification 이미 처리됨) | qrStatus 시점 "도킹성공" | "도킹성공" | 지연 코드 skip ✓ |
| 이미 충전 중 | carStatus = "충전중" | "충전중" | 지연 코드 skip ✓ |

---

## 6. 배포 후 확인 로그

```
# 급속 계열 (5초 후 트리거)
INFO  qrStatus 급속 대응(5초 후) - tb_car_status 도킹성공 업데이트: rechgstId=NUROMXXX, rechgrId=XX, connectorId=X

# 완속 정상 (5초 후 skip)
DEBUG qrStatus 급속 대응(5초 후) - 이미 처리됨(상태=도킹성공): rechgstId=NUROMXXX, rechgrId=XX, connectorId=X
```

---

## 7. 원인 요약 (한 줄)

> 급속충전기 fix가 완속충전기의 StatusNotification(Preparing)보다 먼저 "도킹성공"을 설정하여, Nuro 앱이 상태 변경 이벤트를 감지하지 못해 RemoteStart가 미발송됨.

---

## Version History

| Version | Date | Changes | Author |
|---------|------|---------|--------|
| 1.0 | 2026-06-17 | 완속충전기 RemoteStart 회귀 분석 및 5초 지연 fix | yunho |

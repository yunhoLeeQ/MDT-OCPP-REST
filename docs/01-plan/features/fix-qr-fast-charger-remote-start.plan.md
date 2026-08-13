# fix-qr-fast-charger-remote-start Planning Document

> **Summary**: 모바일 QR 인증 시 급속충전기에서 RemoteStartTransaction이 트리거되지 않아 충전 불가한 버그 수정
>
> **Project**: mdt_ocpp_rest
> **Author**: yunho
> **Date**: 2026-06-16
> **Status**: Draft

---

## Executive Summary

| Perspective | Content |
|-------------|---------|
| **Problem** | 모바일 사용자가 QR 인증 시 완속충전기는 정상 충전되지만 급속충전기에서 RemoteStartTransaction이 트리거되지 않아 충전 불가 |
| **Solution** | `CentralDataTransferController.qrStatus()` 의 급속충전기 대응 로직(tb_car_status "도킹성공" 업데이트)의 실패 조건 진단 및 수정 |
| **Function/UX Effect** | 급속충전기에서도 QR 인증 후 충전이 정상 시작되어 사용자 이탈 및 CS 민원 해소 |
| **Core Value** | 뉴로모빌리티 앱 연동 QR 충전 서비스의 급속/완속 통합 정상화 |

---

## Context Anchor

| Key | Value |
|-----|-------|
| **WHY** | 급속충전기는 qrStatus DataTransfer 수신 후 StatusNotification(Preparing)을 보내지 않아, tb_car_status가 "도킹성공"으로 전환되지 않음 → Nuro App polling 미감지 → RemoteStartTransaction 미발동 |
| **WHO** | 뉴로모빌리티 앱 모바일 사용자 (UserType.M), QR 방식으로 급속충전기 이용 시도 |
| **RISK** | 기존 완속충전기 정상 흐름에 영향 없이 급속 전용 패스를 수정해야 함 |
| **SUCCESS** | 급속충전기에서 QR 인증 후 tb_car_status가 "도킹성공"으로 전환되고 RemoteStartTransaction이 정상 발동 |
| **SCOPE** | CentralDataTransferController.qrStatus() 로직 진단 및 수정 (1개 메소드 집중 수정) |

---

## 1. Overview

### 1.1 Purpose

뉴로모빌리티 앱 QR 인증 충전 시나리오에서 급속충전기(DC)가 충전되지 않는 버그를 수정한다.

### 1.2 Background

**완속충전기 정상 흐름:**
```
Nuro App QR 스캔
  → POST /datatransfer/qrStatus/
    → OCPP DataTransfer "qrStatus" → [완속 충전기]
      → 충전기가 StatusNotification(Preparing) 자동 전송
        → StatusNotificationRequestHandler → tb_car_status = "도킹성공"
          → Nuro App polling 감지 → RemoteStartTransaction 트리거 → 충전 시작
```

**급속충전기 실패 흐름:**
```
Nuro App QR 스캔
  → POST /datatransfer/qrStatus/
    → OCPP DataTransfer "qrStatus" → [급속 충전기]
      → 충전기가 StatusNotification 미전송 ← 프로토콜 차이
        → tb_car_status 미변경, "도킹성공" 전환 안됨
          → Nuro App polling 미감지 → RemoteStartTransaction 미발동 → 충전 불가
```

**기존 워크어라운드 (미작동 중):**
`CentralDataTransferController.java:309~325` 에 급속충전기 대응 코드가 이미 존재하나 4개 조건 중 하나 이상이 실패하여 tb_car_status 업데이트가 되지 않고 있음.

### 1.3 Related Documents

- `CentralDataTransferController.java:284-331` — qrStatus 엔드포인트
- `TbCarStatusRepository.java` — tb_car_status 조회
- `StatusNotificationRequestHandler.java` — 완속충전기 "도킹성공" 업데이트 경로

---

## 2. Scope

### 2.1 In Scope

- [ ] `CentralDataTransferController.qrStatus()` 의 4개 실패 조건 진단 (로깅으로 확인)
- [ ] `tbCarStatus == null` 케이스 처리 — 레코드 없을 경우 생성 또는 대체 로직
- [ ] `carStatus != "준비완료"` 케이스 처리 — 상태값 조건 완화 또는 상태 재확인
- [ ] `qrResponse` 비-2xx 케이스 처리 — 충전기 응답 무관하게 tb_car_status 처리 가능 여부 검토
- [ ] 수정 후 완속충전기 흐름 회귀 테스트

### 2.2 Out of Scope

- 완속충전기 기존 흐름 변경
- Nuro App 측 ChargerStatusController 수정
- RemoteStartTransaction 자체 로직 변경
- OCPP 프로토콜 급속/완속 표준화

---

## 3. Requirements

### 3.1 Functional Requirements

| ID | Requirement | Priority | Status |
|----|-------------|----------|--------|
| FR-01 | qrStatus 수신 시 급속충전기에서 tb_car_status가 "도킹성공"으로 업데이트되어야 함 | High | Pending |
| FR-02 | tbCarStatus 레코드가 null인 경우에도 graceful하게 처리되어야 함 | High | Pending |
| FR-03 | 완속충전기 기존 흐름(StatusNotification 경로)은 영향받지 않아야 함 | High | Pending |
| FR-04 | 로그를 통해 4개 조건의 통과/실패 여부를 확인 가능해야 함 | Medium | Pending |

### 3.2 Non-Functional Requirements

| Category | Criteria | Measurement Method |
|----------|----------|-------------------|
| 안전성 | 완속충전기 회귀 없음 | 기존 완속 충전 테스트 수동 검증 |
| 가시성 | 급속 대응 코드 실행 시 INFO 로그 출력 | 로그 확인 |

---

## 4. 원인 진단 분석

### 4.1 실패 조건 분석

**현재 코드 (`CentralDataTransferController.java:313-325`):**

```java
if (data.getStatus() == DataTransferStatus.Accepted       // 조건 A
        && qrResponse.getStatusCode().is2xxSuccessful()) { // 조건 B
    TbCarStatus tbCarStatus = tbCarStatusRepository
            .findByChargeBoxIdAndChargePointIdAndConnectorId(
                    data.getRechgstId(), data.getRechgrId(), data.getConnectorId())
            .orElse(null);
    if (tbCarStatus != null                                // 조건 C
            && "준비완료".equals(tbCarStatus.getCarStatus())) { // 조건 D
        tbCarStatus.setCarStatus("도킹성공");
        tbCarStatusRepository.save(tbCarStatus);
    }
}
```

### 4.2 의심 원인 우선순위

| 순위 | 조건 | 의심 내용 | 확인 방법 |
|------|------|-----------|-----------|
| **1순위** | 조건 C: `tbCarStatus == null` | Nuro App이 tb_car_status 생성 시 `chargeBoxId`, `chargePointId`, `connectorId` 컬럼을 set하지 않거나, 급속충전기 `connectorId` 형식이 다름 (예: `"1"` vs `"01"`) | DB 직접 조회, 로그 추가 |
| **2순위** | 조건 D: `carStatus != "준비완료"` | 급속충전기 세션 초기화 시 다른 상태값 ("준비완료" 대신 null 또는 다른 문자열) | DB 조회 |
| **3순위** | 조건 B: `qrResponse` 비-2xx | 급속충전기 WebSocket 오류, DataTransfer reject | WebSocket 서버 로그 |
| **4순위** | 조건 A: `data.getStatus() != Accepted` | Nuro App이 Accepted 외 값을 전송하는 시나리오 | 요청 로그 |

### 4.3 추가 의심 포인트: connectorId 타입 불일치

`TbCarStatusRepository`의 쿼리:
```java
findByChargeBoxIdAndChargePointIdAndConnectorId(String chargeBoxId, String chargePointId, String connectorId)
```

`data.getConnectorId()`가 반환하는 값의 형식이 Nuro App이 저장한 `connectorId`와 다를 수 있음.
- 예: `data.getConnectorId()` = `"1"` vs DB 저장값 = `"01"` 또는 `" 1"`

---

## 5. Success Criteria

### 5.1 Definition of Done

- [ ] 급속충전기 QR 인증 후 tb_car_status.car_status = "도킹성공" 전환 확인
- [ ] Nuro App RemoteStartTransaction 트리거 확인 (또는 시뮬레이션)
- [ ] 완속충전기 흐름 회귀 없음 확인
- [ ] INFO 로그로 급속 대응 코드 실행 경로 추적 가능

### 5.2 검증 체크리스트

- [ ] 급속충전기 세션에서 tb_car_status 레코드 DB 확인
- [ ] `connectorId` 값 형식 일치 여부 확인
- [ ] `carStatus` 초기값 확인
- [ ] qrStatus 요청 후 로그에서 "도킹성공 업데이트" 메시지 확인

---

## 6. Risks and Mitigation

| Risk | Impact | Likelihood | Mitigation |
|------|--------|------------|------------|
| 완속충전기 StatusNotification 경로와 급속 수동 업데이트 경로 중복 실행 | Medium | Low | 조건 분기 명확화 또는 멱등성 보장 |
| tb_car_status 레코드 신규 생성 시 tokenId 없어 PK 오류 | High | Medium | tokenId 획득 가능 여부 확인 후 생성 여부 결정 |
| Nuro App polling 타이밍 이슈 (도킹성공 전환 전 polling 완료) | Medium | Low | 현상 추가 모니터링 |

---

## 7. Impact Analysis

### 7.1 Changed Resources

| Resource | Type | Change Description |
|----------|------|--------------------|
| `CentralDataTransferController.java` | Java Service | qrStatus() 메소드 — 조건 분기 및 로깅 수정 |
| `tb_car_status` (DB) | DB Table | 급속충전기 세션에서 "도킹성공" 업데이트 정상화 |

### 7.2 Current Consumers

| Resource | Operation | Code Path | Impact |
|----------|-----------|-----------|--------|
| `CentralDataTransferController.qrStatus()` | WRITE | `POST /datatransfer/qrStatus/` ← Nuro App 호출 | 수정 대상 |
| `tb_car_status` | READ | Nuro App ChargerStatusController (polling) | 수정 후 정상 전환 감지 |
| `tb_car_status` | WRITE | `StatusNotificationRequestHandler` (완속 경로) | 변경 없음 |
| `tb_car_status` | WRITE | `StartTransactionRequestHandler` (충전중 전환) | 변경 없음 |
| `tb_car_status` | WRITE | `StopTransactionRequestHandler` (부분취소성공 전환) | 변경 없음 |

---

## 8. 구현 방향

### 8.1 진단 우선 접근

수정 전 **진단 로그를 먼저 추가**하여 실제 실패 원인을 특정한다.

```java
// 진단 로그 추가 예시
if (data.getStatus() == DataTransferStatus.Accepted
        && qrResponse.getStatusCode().is2xxSuccessful()) {
    TbCarStatus tbCarStatus = tbCarStatusRepository
            .findByChargeBoxIdAndChargePointIdAndConnectorId(
                    data.getRechgstId(), data.getRechgrId(), data.getConnectorId())
            .orElse(null);
    
    // 진단 로그 (배포 전 추가)
    log.info("[급속충전기 진단] tbCarStatus={}, carStatus={}, rechgstId={}, rechgrId={}, connectorId={}",
        tbCarStatus != null ? "found" : "NULL",
        tbCarStatus != null ? tbCarStatus.getCarStatus() : "N/A",
        data.getRechgstId(), data.getRechgrId(), data.getConnectorId());
    
    if (tbCarStatus != null && "준비완료".equals(tbCarStatus.getCarStatus())) {
        tbCarStatus.setCarStatus("도킹성공");
        tbCarStatusRepository.save(tbCarStatus);
        log.info("[급속충전기] tb_car_status 도킹성공 업데이트 완료");
    }
}
```

### 8.2 수정 방향 (진단 결과에 따라 선택)

**Case A: tbCarStatus == null**
- Nuro App이 tb_car_status를 생성할 때 `chargeBoxId`, `chargePointId`, `connectorId`를 set하지 않음
- → 해결: `findByTokenId(tokenId)`로 대체 조회 후 해당 필드 update, 또는 tokenId 기반으로 조회 후 위치 정보 채워서 저장

**Case B: connectorId 형식 불일치**
- → 해결: connectorId 정규화 로직 추가 (trim, Integer.parseInt 후 재변환 등)

**Case C: carStatus가 "준비완료"가 아님**
- → 해결: 조건을 `"준비완료".equals(status) || "도킹대기".equals(status)` 등으로 확장, 또는 null-safe 처리

**Case D: qrResponse 비-2xx**
- → 해결: qrResponse 조건 분리 — 충전기 응답 성공 여부와 무관하게 tb_car_status 업데이트 시도

---

## 9. Next Steps

1. [x] 코드베이스 분석 완료 (본 Plan)
2. [ ] 진단 로그 추가 후 급속충전기 실제 테스트 또는 DB 확인
3. [ ] 실패 조건 특정 후 수정 구현 (`/pdca do fix-qr-fast-charger-remote-start`)
4. [ ] 완속/급속 통합 검증

---

## Version History

| Version | Date | Changes | Author |
|---------|------|---------|--------|
| 0.1 | 2026-06-16 | 초기 작성 — 코드 분석 기반 원인 진단 | yunho |
| 1.0 | 2026-06-16 | 급속충전기 fix 배포 (즉시 "도킹성공" 업데이트) | yunho |
| 1.1 | 2026-06-17 | 완속충전기 회귀 발견 → 5초 지연 업데이트 방식으로 변경. 상세: `fix-qrstatus-slow-charger-remotestart-regression.report.md` | yunho |

# Plan: fix-centralsystemdatatransfer-500

> CentralSystemDataTransfer CALLRESULT 처리 시 500 Internal Server Error 버그 수정

---

## Executive Summary

| 관점 | 내용 |
|------|------|
| **Problem** | 충전기가 CSMS의 DataTransfer(qrStatus)에 Accepted로 응답할 때 REST 서버가 500 에러를 반환하여 QR 인증 흐름이 중단됨 |
| **Solution** | `OcppResultHandlerRegistry`의 NPE 방어 및 `CentralSystemDataTransfer` CALLRESULT 핸들러 등록 누락 수정 |
| **Functional UX Effect** | QR 인증 후 충전기가 Preparing 상태로 정상 진입, 충전 시작까지 오류 없이 진행됨 |
| **Core Value** | OCPP 서버의 안정성 확보 및 MODERNTEC 충전기 QR 인증 플로우 정상화 |

---

## Context Anchor

| 항목 | 내용 |
|------|------|
| **WHY** | QR 인증 흐름에서 서버 500 에러로 충전 세션이 비정상 종료되는 운영 장애 발생 |
| **WHO** | NUROM041 충전소, MODERNTEC 급속충전기(충전기 15번), QR 인증 사용자 |
| **RISK** | NPE 미수정 시 모든 CentralSystemDataTransfer CALLRESULT가 500으로 실패 (qrStatus, changemode, seqrechg 등 전체 영향) |
| **SUCCESS** | `/callresult/centralsystemdatatransfer/` 요청이 200 OK로 정상 처리됨 |
| **SCOPE** | `OcppResultHandlerRegistry.java` NPE 수정 + `DataTransferConfirmationHandler` 등록 로직 수정 (2파일) |

---

## 1. 장애 배경 및 요구사항

### 1.1 발생 상황

- **일시**: 2026-04-17 15:06:16
- **충전소**: NUROM041 / 충전기 15번 (MODERNTEC)
- **흐름**: CSMS → `DataTransfer(qrStatus: Accepted)` → 충전기 → `CALLRESULT {status: Accepted}` → 서버
- **장애 지점**: OCPP 서버(9009)가 CALLRESULT를 REST 서버(10009)로 포워딩 시 500 에러

### 1.2 영향 범위

`CentralSystemDataTransfer` Action으로 전송되는 모든 CALL의 CALLRESULT가 영향받음:

| messageId | 영향 여부 |
|-----------|----------|
| qrStatus | 영향 (장애 발생 확인) |
| changemode.req | 영향 (잠재적) |
| seqrechg | 영향 (잠재적) |
| paymentSet | 영향 (잠재적) |
| fullsocSet | 영향 (잠재적) |
| appPaymentResult | 영향 (잠재적) |

---

## 2. 근본 원인 분석

### 버그 1: `confTypeOf()` 중복 매핑 — 핸들러 미등록

**위치**: `OcppAction.java:69,83` + `OcppResultHandlerRegistry.java:43~48`

`OcppAction` enum에서 두 Action이 동일한 confType 공유:

```java
// OcppAction.java
ChargePointDataTransfer(..., DataTransferConfirmation.class),   // line 69
CentralSystemDataTransfer(..., DataTransferConfirmation.class), // line 83 — 동일!
```

`initFlows()` 에서 `confTypeOf(DataTransferConfirmation.class)`는 enum 순서상 **첫 번째 매치**인 `ChargePointDataTransfer`만 반환 → `CentralSystemDataTransfer`가 handlers Map에 **등록되지 않음**.

### 버그 2: handler null 시 NPE — 500 직접 원인

**위치**: `OcppResultHandlerRegistry.java:56~59`

```java
WebSocketInitiatedOcppConfHandler<T> handler = handlers.get(info.getOcppAction()); // → null
if (handler == null)
    info.addToCallError(...);    // early return 없음!
info.setHandler(handler.getClass().getCanonicalName()); // → NullPointerException → 500
```

---

## 3. 수정 요구사항

### 필수 (Must)

| ID | 요구사항 |
|----|----------|
| R1 | `OcppResultHandlerRegistry.handleMessage()`에서 handler가 null일 때 NPE 없이 안전하게 종료 |
| R2 | `CentralSystemDataTransfer` CALLRESULT가 적절한 핸들러로 처리됨 |
| R3 | 기존 `ChargePointDataTransfer` CALLRESULT 처리에 영향 없음 |

### 선택 (Should)

| ID | 요구사항 |
|----|----------|
| R4 | handler 미등록 시 명확한 에러 로그 출력 |
| R5 | `CentralSystemDataTransfer` CALLRESULT 수신 시 정상 처리 로그 확인 가능 |

---

## 4. 설계 방향

### Option A — `initFlows()` 직접 수정 (추천)

`DataTransferConfirmationHandler`를 `CentralSystemDataTransfer` action에도 명시적으로 등록:

```java
// OcppResultHandlerRegistry.initFlows() 수정
map.put(OcppAction.ChargePointDataTransfer, dataTransferHandler);
map.put(OcppAction.CentralSystemDataTransfer, dataTransferHandler); // 명시 추가
```

**장점**: 최소 변경, 기존 로직 보존  
**단점**: 두 Action을 동일 핸들러로 처리 (현재는 둘 다 no-op이므로 무방)

### Option B — `CentralSystemDataTransfer` 전용 핸들러 신규 생성

별도 `CentralSystemDataTransferConfirmationHandler` 클래스 생성.

**장점**: 향후 비즈니스 로직 추가 용이  
**단점**: 현재 qrStatus 응답에 별도 처리가 없어 over-engineering

### 권장: Option A 채택 (즉각 안정화 우선)

---

## 5. 수정 파일 목록

| 파일 | 수정 내용 |
|------|----------|
| `OcppResultHandlerRegistry.java` | handler null 시 early return 추가 (R1) |
| `OcppResultHandlerRegistry.java` | `initFlows()`에서 `CentralSystemDataTransfer` 핸들러 명시 등록 (R2) |

---

## 6. 성공 기준

| 기준 | 검증 방법 |
|------|----------|
| `/callresult/centralsystemdatatransfer/` 요청이 200 OK 반환 | 로그 확인 |
| NPE 스택트레이스 미발생 | 로그 확인 |
| 충전기 QR 인증 흐름 정상 완료 (Preparing → Charging) | 실기기 테스트 |
| 기존 ChargePointDataTransfer CALLRESULT 정상 동작 | 회귀 확인 |

---

## 7. 위험 요소

| 위험 | 대응 |
|------|------|
| `CentralSystemDataTransfer` CALLRESULT에 향후 비즈니스 로직 필요 시 핸들러 분리 필요 | Option B로 전환 시점 명시적 결정 필요 |
| 동일 핸들러 공유로 디버깅 시 혼동 가능 | 로그에 action 명 명시 |

---

*Plan 작성일: 2026-04-17*  
*담당: yunho*

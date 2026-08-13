# restore-callerror-send Planning Document

> **Summary**: Internal Error 발생 시 OCPP CallError(Message Type ID 4) 전송 복원
>
> **Project**: mdt_ocpp_rest
> **Author**: yunho
> **Date**: 2026-05-12
> **Status**: Draft

---

## Executive Summary

| Perspective | Content |
|-------------|---------|
| **Problem** | InternalError 발생 시 catch 블록에서 callError를 추가하더라도 try 블록 내부에 전송 코드가 위치해 있어 실제로 Message Type ID 4가 충전기에 전달되지 않음 |
| **Solution** | `OcppReqHandlerRegistry` 및 `OcppResultHandlerRegistry` 양쪽에서 callError 전송 코드를 try-catch 블록 밖으로 이동하여 예외 발생 여부와 무관하게 항상 전송되도록 복원 |
| **Function/UX Effect** | 충전기 이슈로 InternalError 발생 시 서버가 OCPP 표준에 맞게 CallError(MessageTypeId=4)를 응답하고, 충전기 측에서 정상 처리 |
| **Core Value** | OCPP 1.6 프로토콜 표준 준수 + 충전기 펌웨어 수정 이후 에러 흐름 정상화 |

---

## Context Anchor

| Key | Value |
|-----|-------|
| **WHY** | 충전기 펌웨어 버그로 인해 CallError 수신 시 충전이 중단되던 문제가 충전기 측에서 수정됨. 기존에 막아놨던 CallError 전송 로직을 원복해야 함 |
| **WHO** | OCPP 충전기와 통신하는 CS(Central System) 서버 로직 |
| **RISK** | 일부 충전기 펌웨어가 아직 업데이트되지 않은 경우 재발 가능. 충전기 모델별 CallError 처리 방식 차이 |
| **SUCCESS** | try-catch 이후에 callError 전송 코드가 실행되어, InternalError 시 Message Type ID 4가 충전기에 정상 전달됨 |
| **SCOPE** | OcppReqHandlerRegistry, OcppResultHandlerRegistry 2개 파일 수정 |

---

## 1. Overview

### 1.1 Purpose

OCPP 1.6 프로토콜에서 서버(CS)가 요청 처리 중 오류 발생 시 `[4, "<uniqueId>", "<errorCode>", "<errorDescription>", {}]` 형태의 CallError를 충전기에 반드시 응답해야 합니다. 이전에 충전기 펌웨어 버그(CallError 수신 시 충전 중단)로 인해 CallError 전송을 막아두었으나, 충전기 측 수정 완료에 따라 원래대로 복원합니다.

### 1.2 Background

**현재 구조의 문제점:**

```
try {
    handler.handleMessage(info);          // ← 여기서 예외 발생 시
    ...
    callResult 전송
    call 전송
    callError 전송  // ← try 내부에 있어서 예외 발생 시 실행 안 됨
} catch(Throwable t) {
    info.addToCallError(InternalError, ...)  // ← 추가는 되지만
    // 전송 코드 없음 → 충전기에 응답 없이 무시됨
}
```

**목표 구조 (복원 후):**

```
try {
    handler.handleMessage(info);
    ...
    callResult 전송
    call 전송
} catch(Throwable t) {
    info.addToCallError(InternalError, ...)
} finally or after catch {
    callError 전송  // ← 항상 실행
}
```

### 1.3 Related Documents

- OCPP 1.6 Specification §4 (Message Types)

---

## 2. Scope

### 2.1 In Scope

- [ ] `OcppReqHandlerRegistry.handleMessage()` — callError 전송 위치를 try-catch 이후로 이동
- [ ] `OcppResultHandlerRegistry.handleMessage()` — 동일하게 callError 전송 위치 이동
- [ ] callResult/call 전송은 try 내부에 유지 (정상 흐름에서만 전송)

### 2.2 Out of Scope

- 충전기 모델별 선택적 CallError 전송 로직 (해당 요구 없음)
- CallError 발생 후 재시도 메커니즘
- 다른 핸들러 로직 변경

---

## 3. Requirements

### 3.1 Functional Requirements

| ID | Requirement | Priority | Status |
|----|-------------|----------|--------|
| FR-01 | handler 처리 중 예외(Throwable) 발생 시 InternalError CallError가 충전기로 전송되어야 함 | High | Pending |
| FR-02 | 정상 처리 시 handler 내부에서 명시적으로 추가한 callError도 전송되어야 함 | High | Pending |
| FR-03 | callResult/call 전송은 기존과 동일하게 예외 없을 때만 실행 | High | Pending |
| FR-04 | `OcppReqHandlerRegistry`와 `OcppResultHandlerRegistry` 양쪽 모두 적용 | High | Pending |

### 3.2 Non-Functional Requirements

| Category | Criteria | Measurement Method |
|----------|----------|-------------------|
| 프로토콜 준수 | OCPP 1.6 §4 — 모든 Call에 대해 CallResult 또는 CallError 중 하나 반드시 응답 | 로그 확인 |
| 안정성 | callError 전송 실패해도 서버 다운 없이 로그만 남김 | 예외 처리 확인 |

---

## 4. Success Criteria

### 4.1 Definition of Done

- [ ] `OcppReqHandlerRegistry` 수정 완료 — callError 전송이 try-catch 블록 이후 실행
- [ ] `OcppResultHandlerRegistry` 수정 완료 — 동일
- [ ] 예외 발생 시나리오에서 로그에 callError 전송 확인
- [ ] 정상 흐름(callResult) 동작 회귀 없음

### 4.2 Quality Criteria

- [ ] 기존 callResult/call 전송 동작에 회귀 없음
- [ ] try-catch-finally 또는 try 밖 전송 중 코드 일관성 유지

---

## 5. Risks and Mitigation

| Risk | Impact | Likelihood | Mitigation |
|------|--------|------------|------------|
| 일부 충전기 펌웨어 미업데이트 → CallError 수신 시 충전 중단 재발 | High | Low | 배포 전 대상 충전기 펌웨어 버전 확인 |
| callError와 callResult 동시 전송 (handler가 양쪽 모두 add한 경우) | Medium | Low | 기존 로직 확인: handler는 둘 중 하나만 add하도록 설계됨 |

---

## 6. Impact Analysis

### 6.1 Changed Resources

| Resource | Type | Change Description |
|----------|------|--------------------|
| `OcppReqHandlerRegistry.handleMessage()` | Service Method | callError 전송 코드를 try 블록 밖으로 이동 |
| `OcppResultHandlerRegistry.handleMessage()` | Service Method | 동일 |

### 6.2 Current Consumers

| Resource | Operation | Code Path | Impact |
|----------|-----------|-----------|--------|
| `OcppReqHandlerRegistry` | handleMessage | 충전기→서버 모든 Request 처리 진입점 | callError 전송 복원 |
| `OcppResultHandlerRegistry` | handleMessage | 서버→충전기 Call에 대한 Confirmation(응답) 처리 진입점 | callError 전송 복원 |

### 6.3 Verification

- [ ] AuthorizeRequest 처리 흐름 확인
- [ ] StartTransactionRequest 처리 흐름 확인
- [ ] StopTransactionRequest 처리 흐름 확인
- [ ] DataTransferRequest 처리 흐름 확인

---

## 7. Implementation Guide

### 변경 대상 코드 (OcppReqHandlerRegistry)

**Before:**
```java
try {
    alertService.updateChargerOnlineStatus(info);
    handler.handleMessage(info);
    Optional.ofNullable(info.getToWebSocketCallResult())...callResult...;
    Optional.ofNullable(info.getToWebSocketCall())...call...;
    Optional.ofNullable(info.getToWebSocketCallError())...callError...;  // ← 여기
} catch(Throwable t) {
    info.addToCallError(ErrorCode.InternalError, t.getMessage(), t);
}
```

**After:**
```java
try {
    alertService.updateChargerOnlineStatus(info);
    handler.handleMessage(info);
    Optional.ofNullable(info.getToWebSocketCallResult())...callResult...;
    Optional.ofNullable(info.getToWebSocketCall())...call...;
} catch(Throwable t) {
    info.addToCallError(ErrorCode.InternalError, t.getMessage(), t);
}
// try-catch 블록 밖에서 callError 전송 (항상 실행)
Optional.ofNullable(info.getToWebSocketCallError())...callError...;  // ← 이동
```

동일 패턴을 `OcppResultHandlerRegistry`에도 적용.

---

## 8. Next Steps

1. [ ] `/pdca design restore-callerror-send` 으로 Design 문서 작성 (간단한 수정이므로 생략 가능)
2. [ ] 직접 구현 진행
3. [ ] 로그 확인 후 배포

---

## Version History

| Version | Date | Changes | Author |
|---------|------|---------|--------|
| 0.1 | 2026-05-12 | Initial draft | yunho |

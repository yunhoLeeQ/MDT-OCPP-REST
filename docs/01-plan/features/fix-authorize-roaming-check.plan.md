# Plan: fix-authorize-roaming-check

> Authorize 단계에서 로밍 미등록 카드(tb_user_auth 미존재) 에 대해 Invalid 응답하도록 수정

---

## Executive Summary

| 관점 | 내용 |
|------|------|
| **Problem** | 로밍 미등록 K타입 카드가 환경부 API(kmeGlobalAuthorize)로 Accepted 처리되어 충전기 화면이 전환되지만, DataTransfer Authorize에서는 Rejected되어 인증 결과가 불일치함 |
| **Solution** | `AuthorizeRequestHandler`에서 K타입 비멤버십 카드의 Accepted 조건을 `romingReturn == 0`(tb_user_auth 로컬 인증 성공)으로 한정 |
| **Functional UX Effect** | 로밍 미등록 카드 태깅 시 Authorize 단계에서 즉시 Invalid 응답 → 충전기 화면 전환 없이 인증 실패 안내 |
| **Core Value** | Authorize와 DataTransfer Authorize 인증 결과 일관성 확보, 잘못된 화면 전환으로 인한 사용자 혼란 방지 |

---

## Context Anchor

| 항목 | 내용 |
|------|------|
| **WHY** | Authorize Accept → 화면전환 → DataTransfer Reject 순서로 발생해 충전기가 인증 실패 상태에서 충전 대기 화면을 표시하는 불일치 장애 |
| **WHO** | 환경부에 등록됐지만 로밍 미설정된 카드 사용자 (tb_user_auth 미존재 K타입) |
| **RISK** | romingReturn 변수가 instance 필드여서 동시 요청 시 race condition 가능성 존재 (현재도 동일한 리스크, 이번 수정 범위 외) |
| **SUCCESS** | 로밍 미등록 K타입 카드 Authorize 요청 시 Invalid 응답, DataTransfer Authorize 호출 자체가 발생하지 않음 |
| **SCOPE** | `AuthorizeRequestHandler.java` 단일 파일, else 브랜치 1줄 변경 |

---

## 1. 장애 배경 및 요구사항

### 1.1 발생 상황

- **카드 유형**: K타입 (환경부 카드), 비멤버십 (`tb_membership_card` 미존재)
- **조건**: `tb_user_auth`에 없음(로밍 미등록) + 환경부 API(`kmeGlobalAuthorize`)에는 등록됨
- **흐름**:
  1. 충전기 → `Authorize(idTag: K...)` → 서버
  2. `kmeLocalAuthorize` 실패 (`tb_user_auth` 미존재, `romingReturn = 2`)
  3. `kmeGlobalAuthorize` 성공 (환경부 API Accept, `romingReturn = 1`)
  4. `isSelectedKME = true` → `AuthorizationStatus.Accepted` 응답
  5. 충전기: Authorize Accepted → **화면 전환** (충전 준비 화면)
  6. 충전기 → `DataTransfer(Authorize)` → 서버
  7. `tb_user_auth` null → 로밍 단가 조회 불가 → `Rejected` 응답
  8. 충전기: DataTransfer Rejected → 인증 실패 (화면 전환 후 실패)

### 1.2 현재 코드 문제

**위치**: `AuthorizeRequestHandler.java:154-156`

```java
// 현재 (문제)
} else {
    tr.setAuthStatus(isSelectedKME ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
}
```

`isSelectedKME`는 `kmeLocalAuthorize` OR `kmeGlobalAuthorize` 결과. 환경부만 등록된 카드도 `true`가 되어 Accepted 처리됨.

---

## 2. 근본 원인 분석

### romingReturn 값 의미

| 값 | 설정 위치 | 의미 |
|----|-----------|------|
| `0` | `kmeLocalAuthorize` 성공 | `tb_user_auth` 존재 + 활성화 (로밍 등록 카드) |
| `1` | `kmeGlobalAuthorize` 성공 | 환경부 API 등록만 됨 (`tb_user_auth` 미존재 가능) |
| `2` | 인증 실패 | 비활성화 또는 환경부 API 거부 |
| `3` | 예외 발생 | 초기값, 환경부 API 예외 |

`romingReturn == 0`만이 DataTransfer Authorize가 성공할 수 있는 조건 (`tb_user_auth` 존재 보장).

---

## 3. 수정 요구사항

### 필수 (Must)

| ID | 요구사항 |
|----|----------|
| R1 | K타입 비멤버십 카드에서 `romingReturn == 0`(로컬 인증 성공)일 때만 `Accepted` 응답 |
| R2 | `romingReturn == 1`(환경부 전역 인증만 성공)인 경우 `Invalid` 응답 |
| R3 | 멤버십 카드(`tokenId != null`) 처리 로직은 기존과 동일하게 유지 |
| R4 | 기존 로밍 등록 카드(`tb_user_auth` 존재 + 활성) Accepted 동작 유지 |

### 선택 (Should)

| ID | 요구사항 |
|----|----------|
| R5 | `romingReturn == 1` 로 Invalid 처리된 경우 명확한 로그 출력 |

---

## 4. 설계 방향

### 수정 내용 (1줄 변경)

**파일**: `AuthorizeRequestHandler.java:155`

```java
// 변경 전
tr.setAuthStatus(isSelectedKME ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);

// 변경 후
tr.setAuthStatus(romingReturn == 0 ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
```

### 동작 비교

| 카드 상태 | romingReturn | 변경 전 | 변경 후 |
|-----------|-------------|---------|---------|
| tb_user_auth 존재 + 활성 | 0 | Accepted | Accepted (동일) |
| tb_user_auth 없음 + 환경부 등록 | 1 | Accepted ⚠️ | **Invalid** ✅ |
| tb_user_auth 비활성 + 환경부 등록 | 1 or 2 | Accepted ⚠️ | **Invalid** ✅ |
| 환경부 미등록 | 2 or 3 | Invalid | Invalid (동일) |

---

## 5. 수정 파일 목록

| 파일 | 수정 내용 |
|------|----------|
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java` | L155: `isSelectedKME` → `romingReturn == 0` 조건 변경 |

---

## 6. 성공 기준

| 기준 | 검증 방법 |
|------|----------|
| 로밍 미등록 K타입 카드 Authorize 요청 시 `Invalid` 응답 | 로그 확인 (`authStatus = Invalid`) |
| 로밍 등록 카드 Authorize 요청 시 `Accepted` 응답 유지 | 로그 확인 (`authStatus = Accepted`) |
| 멤버십 카드(모던텍/뉴로) 인증 흐름 무영향 | 기존 동작 회귀 확인 |
| DataTransfer Authorize 불일치 현상 미발생 | 충전기 화면 전환 후 거부 현상 없음 |

---

## 7. 위험 요소

| 위험 | 대응 |
|------|------|
| `romingReturn`이 instance 필드여서 동시 요청 시 race condition 가능 | 이번 수정 범위 외, 별도 리팩토링 이슈로 관리 |
| 환경부에만 등록된 카드가 실제로 로밍 지원 예정이라면 로직 재검토 필요 | 기획/운영팀과 로밍 카드 등록 프로세스 확인 |

---

*Plan 작성일: 2026-04-22*  
*담당: yunho*

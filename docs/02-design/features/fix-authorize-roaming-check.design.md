# Design: fix-authorize-roaming-check

> Authorize 단계 로밍 미등록 카드 Invalid 처리 — Option A (직접 수정)

---

## Context Anchor

| 항목 | 내용 |
|------|------|
| **WHY** | Authorize Accept → 화면전환 → DataTransfer Reject 순서로 발생해 충전기가 인증 실패 상태에서 충전 대기 화면을 표시하는 불일치 장애 |
| **WHO** | 환경부에 등록됐지만 로밍 미설정된 카드 사용자 (tb_user_auth 미존재 K타입) |
| **RISK** | romingReturn 인스턴스 필드 race condition 가능성 존재 (이번 수정 범위 외) |
| **SUCCESS** | 로밍 미등록 K타입 카드 Authorize 요청 시 Invalid 응답, DataTransfer Authorize 불일치 현상 없음 |
| **SCOPE** | `AuthorizeRequestHandler.java` 단일 파일, else 브랜치 1줄 변경 |

---

## 1. 선택 설계안: Option A — 직접 수정

### 1.1 현재 흐름의 문제

```
[충전기] Authorize(idTag: K...) → [서버]
  └─ kmeLocalAuthorize()   → false  (tb_user_auth 미존재, romingReturn=2)
  └─ kmeGlobalAuthorize()  → true   (환경부 API 성공, romingReturn=1)
  └─ isSelectedKME = true
  └─ else 브랜치: isSelectedKME ? Accepted : Invalid  →  Accepted ⚠️

[충전기] 화면 전환 (충전 준비)

[충전기] DataTransfer(Authorize) → [서버]
  └─ tb_user_auth 조회 → null (로밍 미등록)
  └─ 로밍 단가 조회 실패 → Rejected ⚠️

결과: 화면 전환 후 인증 실패 (불일치)
```

### 1.2 수정 후 흐름

```
[충전기] Authorize(idTag: K...) → [서버]
  └─ kmeLocalAuthorize()   → false  (romingReturn=2)
  └─ kmeGlobalAuthorize()  → true   (romingReturn=1)
  └─ else 브랜치: romingReturn == 0 ? Accepted : Invalid  →  Invalid ✅

[충전기] 화면 전환 없음, 인증 실패 안내

DataTransfer Authorize 호출 자체 미발생 ✅
```

---

## 2. 수정 위치 상세

**파일**: `src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java`

**위치**: `handleMessage()` 메서드 내 K타입 처리 else 브랜치 (L154~156)

```java
// 변경 전 (현재)
} else {
    tr.setAuthStatus(isSelectedKME ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
}

// 변경 후
} else {
    tr.setAuthStatus(romingReturn == 0 ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
}
```

### romingReturn 값 매핑

| 값 | 설정 조건 | 의미 | 변경 후 authStatus |
|----|-----------|------|-------------------|
| `0` | kmeLocalAuthorize 성공 | tb_user_auth 존재 + 활성 (로밍 등록) | **Accepted** ✅ |
| `1` | kmeGlobalAuthorize 성공 | 환경부만 등록 (tb_user_auth 미존재) | **Invalid** ✅ |
| `2` | 인증 실패 | 비활성 또는 환경부 거부 | Invalid (기존 동일) |
| `3` | 초기값/예외 | 예외 발생 | Invalid (기존 동일) |

---

## 3. 영향 범위 분석

### 3.1 변경 영향 없는 케이스

| 케이스 | 흐름 | 영향 |
|--------|------|------|
| 멤버십 카드 (tokenId != null) | if 브랜치 진입, else 미도달 | **없음** |
| C타입 RFID 카드 | K타입 아니므로 else 브랜치 미진입 | **없음** |
| M타입 (차량번호) | K타입 아니므로 else 브랜치 미진입 | **없음** |
| N타입 (신용카드) | K타입 아니므로 else 브랜치 미진입 | **없음** |
| 로밍 등록 K카드 (tb_user_auth 존재+활성) | romingReturn==0 → Accepted | **없음** (기존과 동일) |

### 3.2 변경되는 케이스

| 케이스 | 변경 전 | 변경 후 |
|--------|---------|---------|
| 환경부 등록 + 로밍 미등록 K카드 | Accepted ⚠️ | **Invalid** ✅ |
| 환경부 등록 + tb_user_auth 비활성 K카드 | Accepted ⚠️ | **Invalid** ✅ |

---

## 4. 데이터 모델 / 의존성

### 관련 DB 테이블

| 테이블 | 역할 | 이번 변경 관련 |
|--------|------|---------------|
| `mog.tb_user_auth` | 로밍 카드 등록 (kmeLocalAuthorize에서 조회) | 간접 (romingReturn 결정) |
| `ms.TB_AUTH_TR` | 인증 이력 저장 | 변경 없음 |
| `mog.h_certify` | 인증 실패 이력 저장 | 변경 없음 (Invalid 시 저장 로직 유지) |

---

## 5. 인터페이스 / OCPP 메시지

### Authorize CALLRESULT

```json
// 로밍 미등록 카드 응답 (변경 후)
{
  "idTagInfo": {
    "status": "Invalid",
    "parentIdTag": "K...",
    "expiryDate": null
  }
}
```

---

## 6. 에러 처리

- `Invalid` 응답 시 `h_certify` 이력 저장 로직은 기존 코드(`if (tr.getAuthStatus() == AuthorizationStatus.Invalid)` 블록)에서 자동 처리됨
- 추가 에러 처리 불필요

---

## 7. 보안 / 정책

- 로밍 미등록 카드의 충전 차단이 핵심 정책: `Invalid` 응답이 올바른 동작
- 환경부 등록 여부만으로 충전 허용하는 것은 로밍 협약 위반 가능

---

## 8. 테스트 계획

| 케이스 | 입력 | 기대 결과 |
|--------|------|----------|
| 로밍 등록 K카드 (tb_user_auth 존재+활성) | `romingReturn=0` | `Accepted` |
| 환경부만 등록 K카드 (tb_user_auth 미존재) | `romingReturn=1` | `Invalid` |
| 환경부 미등록 K카드 | `romingReturn=2` | `Invalid` |
| 멤버십 카드 (tokenId != null) | if 브랜치 진입 | 기존 로직 유지 |

---

## 9. 구현 가이드

### 9.1 수정 순서

1. `AuthorizeRequestHandler.java` L155 수정 (1줄 변경)
2. 빌드 확인
3. 로그에서 `authStatus = Invalid` 확인 (로밍 미등록 카드 케이스)

### 9.2 Session Guide

**Module Map**

| Module | 파일 | 작업 |
|--------|------|------|
| M1 | `AuthorizeRequestHandler.java` | L155 조건식 변경 (1줄) |

**권장 세션**: 단일 세션 (M1 하나)

---

*Design 작성일: 2026-04-22*  
*담당: yunho*  
*채택 설계안: Option A — 직접 수정*

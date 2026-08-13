# Plan: fix-authorize-non-nuro-user-check

> 비뉴로 충전소 Authorize 단계에서 M타입 사용자를 `tb_users` 테이블로 존재 여부 검증

---

## Executive Summary

| 관점 | 내용 |
|------|------|
| **Problem** | 비뉴로 충전소 M타입 인증 시 `tb_users` 검증 없이 무조건 `Accepted` — 미존재 사용자도 충전 허용 |
| **Solution** | 비뉴로 분기에서 `tbUsersRepository.findByTokenId()`로 `tb_users` 조회 후 존재 여부만 검증 |
| **Functional UX Effect** | 미등록·미존재 회원 태깅 시 Authorize 단계에서 즉시 `Invalid` 응답 |
| **Core Value** | 전체 충전소에서 M타입 회원 인증 정확도 통일, 비정상 사용자 충전 허용 방지 |

---

## Context Anchor

| 항목 | 내용 |
|------|------|
| **WHY** | 뉴로 충전소는 `tb_nuro_users` 검증을 추가했으나, 비뉴로 충전소는 여전히 M타입을 무검증 Accepted 처리 — 동일한 보안 기준 적용 필요 |
| **WHO** | `tb_users`에 미존재하는 상태로 비뉴로 충전소에서 M타입 인증 시도하는 사용자 |
| **RISK** | `TbUsersRepository`를 `AuthorizeRequestHandler`에 신규 주입 필요 |
| **SUCCESS** | 비뉴로 충전소 미존재 M타입 → Invalid, `tb_users` 존재 사용자 → Accepted (기존 동작 유지) |
| **SCOPE** | `AuthorizeRequestHandler.java` 단일 파일 수정 — 비뉴로 else 분기 로직 교체 |

---

## 1. 현재 문제

**위치**: `AuthorizeRequestHandler.java` M타입 분기 내 비뉴로 else 블록

```java
// 현재 (문제)
} else {
    tr.setAuthStatus(AuthorizationStatus.Accepted); // tb_users 검증 없음
}
```

비뉴로 충전소에서 M타입이면 idTag 포맷만 맞으면 무조건 통과.

---

## 2. 수정 요구사항

### 필수 (Must)

| ID | 요구사항 |
|----|----------|
| R1 | 비뉴로 충전소 M타입에서 `tb_users.token_id` 존재 여부 조회 |
| R2 | `tb_users` 미존재 시 `AuthorizationStatus.Invalid` 응답 |
| R3 | `tb_users` 존재 시 `AuthorizationStatus.Accepted` 응답 |
| R5 | 뉴로 충전소 M타입 검증 로직 무영향 유지 |

### 선택 (Should)

| ID | 요구사항 |
|----|----------|
| R6 | Invalid 처리 시 사유(미존재/비활성) 구분하여 warn 로그 출력 |

---

## 3. 설계 방향

### 수정 내용

**파일**: `AuthorizeRequestHandler.java` — 비뉴로 else 분기만 교체

```java
// 변경 후
} else {
    TbUsers tbUsers = tbUsersRepository.findByTokenId(tokenId);
    if (tbUsers == null) {
        log.warn("tb_users 미존재 회원 Authorize 차단: tokenId={}, stationId={}", tokenId, master.getKey().getRechgstID());
        tr.setAuthStatus(AuthorizationStatus.Invalid);
    } else {
        tr.setAuthStatus(AuthorizationStatus.Accepted);
    }
}
```

> `tbUsersRepository`는 이미 `AuthorizeRequestHandler`에 주입되어 있지 않으므로 필드 추가 필요.

### 동작 비교

| 충전소 | tb_users 상태 | 변경 전 | 변경 후 |
|-------|-------------|---------|---------|
| 비뉴로 | 존재 | Accepted | Accepted (동일) |
| 비뉴로 | 미존재 | Accepted ⚠️ | **Invalid** ✅ |
| 뉴로 | — | (이전 수정 유지) | (이전 수정 유지) |

---

## 4. 수정 파일 목록

| 파일 | 변경 유형 | 내용 |
|------|----------|------|
| `service/req/AuthorizeRequestHandler.java` | 수정 | `TbUsersRepository` DI 추가, 비뉴로 else 분기 검증 로직 교체 |

---

## 5. 성공 기준

| 기준 | 검증 방법 |
|------|----------|
| 비뉴로 충전소 + tb_users 미존재 → `Invalid` | 로그 확인 (미존재 warn) |
| 비뉴로 충전소 + tb_users 존재 → `Accepted` | 로그 확인 |
| 뉴로 충전소 M타입 로직 무영향 | 기존 뉴로 검증 동작 유지 확인 |

---

## 6. 위험 요소

| 위험 | 대응 |
|------|------|
| `TbUsersRepository`가 `AuthorizeRequestHandler`에 미주입 상태 | `@RequiredArgsConstructor` 필드 추가로 해결 |
| Authorize는 새 충전 시작 시점에만 호출 | 기존 진행 중 거래 영향 없음 |

---

*Plan 작성일: 2026-04-26*  
*담당: yunho*

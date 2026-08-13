# Report: fix-authorize-non-nuro-user-check

> 비뉴로 충전소 Authorize 단계 M타입 미존재 사용자 차단 — PDCA 완료 보고서

---

## Executive Summary

| 관점 | 계획 | 결과 |
|------|------|------|
| **Problem** | 비뉴로 충전소 M타입 인증 시 `tb_users` 검증 없이 무조건 `Accepted` — 미존재 사용자도 충전 허용 | 해결 완료 |
| **Solution** | 비뉴로 else 분기에서 `tbUsersRepository.findByTokenId()`로 존재 여부 검증 추가 | 설계대로 구현 완료 |
| **Functional UX Effect** | `tb_users` 미존재 회원 태깅 시 Authorize 단계에서 즉시 `Invalid` 응답 | 구현 완료 |
| **Core Value** | 뉴로/비뉴로 충전소 전체에서 M타입 회원 인증 기준 통일 | Match Rate 100% |

### 1.3 Value Delivered

| 지표 | 값 |
|------|-----|
| 신규 파일 수 | 0 |
| 수정 파일 수 | 1 (`AuthorizeRequestHandler.java`) |
| 변경 라인 수 | ~8줄 (비뉴로 else 분기 교체 + `TbUsersRepository` DI) |
| Match Rate | 100% |
| 성공 기준 달성 | 4/4 |
| 이터레이션 횟수 | 0 (1회 구현으로 완료) |

---

## 2. 구현 내용

### 2.1 변경 코드

**파일**: `AuthorizeRequestHandler.java`

**변경 전 (문제)**:
```java
} else {
    tr.setAuthStatus(AuthorizationStatus.Accepted); // tb_users 검증 없음
}
```

**변경 후 (수정)**:
```java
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

### 2.2 DI 추가

```java
private final TbUsersRepository tbUsersRepository;
```

---

## 3. 최종 M타입 Authorize 흐름

```
UserType.M
  ├── 뉴로 충전소 (isNuro=true)
  │     ├── tb_nuro_users 존재  → Accepted
  │     └── tb_nuro_users 미존재 → Invalid + warn
  └── 비뉴로 충전소 (isNuro=false)
        ├── tb_users 존재      → Accepted
        └── tb_users 미존재    → Invalid + warn
```

---

## 4. 성공 기준 최종 상태

| 기준 | 상태 | 근거 |
|------|------|------|
| 비뉴로 충전소 + tb_users 미존재 → `Invalid` | ✅ Met | `findByTokenId()` null → `Invalid` + warn 로그 |
| 비뉴로 충전소 + tb_users 존재 → `Accepted` | ✅ Met | `findByTokenId()` 존재 → `Accepted` |
| 뉴로 충전소 M타입 로직 무영향 | ✅ Met | isNuro=true 분기는 별도 유지 |
| K/C/N타입 인증 흐름 무영향 | ✅ Met | M타입 else-if 분기만 수정 |

**성공률: 4/4 (100%)**

---

## 5. Key Decisions

| 결정 | 내용 | 결과 |
|------|------|------|
| `is_enabled` 검증 제외 | `is_enabled`는 시스템 알람 수신 여부 컬럼 — 계정 활성 여부와 무관 | 존재 여부만으로 정확한 검증 |
| 실패 응답 | `Invalid` — "알 수 없는 식별자" | OCPP 표준 준수, 충전기 충전 거부 처리 |
| `TbUsersRepository` 재사용 | 프로젝트에 이미 존재하는 Repository 활용 | 신규 파일 생성 없이 수정 1파일로 완료 |

---

*Report 작성일: 2026-04-26*  
*담당: yunho*  
*PDCA 사이클: Plan → Do → Report (소규모 버그픽스)*

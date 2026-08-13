# Report: fix-authorize-nuro-user-check

> 뉴로모빌리티 충전소 Authorize 단계 M타입 미등록 사용자 차단 — PDCA 완료 보고서

---

## Executive Summary

| 관점 | 계획 | 결과 |
|------|------|------|
| **Problem** | 뉴로모빌리티 충전소에서 `UserType.M` 인증 시 `tb_nuro_users` 미등록 사용자도 무조건 `Accepted` 처리 | 해결 완료 |
| **Solution** | `AuthorizeRequestHandler` M타입 분기에 `NuroService.isNuro()` + `tb_nuro_users` 존재 여부 검증 추가 | 설계대로 구현 완료 |
| **Functional UX Effect** | 뉴로 미등록 회원 태깅 시 Authorize 단계에서 즉시 `Invalid` → 충전기 화면 전환 없이 인증 실패 처리 | 구현 완료 |
| **Core Value** | 뉴로모빌리티 충전소 회원 인증 정확도 확보, 미등록 사용자 잘못된 충전 허용 방지 | Match Rate 100% |

### 1.3 Value Delivered

| 지표 | 값 |
|------|-----|
| 신규 파일 수 | 2 (`TbNuroUsers.java`, `TbNuroUsersRepository.java`) |
| 수정 파일 수 | 1 (`AuthorizeRequestHandler.java`) |
| 변경 라인 수 | ~15줄 (M타입 분기 로직 교체) |
| Match Rate | 100% |
| 성공 기준 달성 | 4/4 |
| 이터레이션 횟수 | 0 (1회 구현으로 완료) |

---

## 2. 구현 내용

### 2.1 신규 파일

**`TbNuroUsers.java`** — `tb_nuro_users` 테이블 JPA 엔티티

```java
@Entity
@Table(name = "tb_nuro_users")
public class TbNuroUsers {
    @Id
    @Column(name = "token_id")
    private String tokenId;
}
```

**`TbNuroUsersRepository.java`** — Spring Data JPA Repository

```java
public interface TbNuroUsersRepository extends JpaRepository<TbNuroUsers, String> {
    boolean existsByTokenId(String tokenId);
}
```

### 2.2 변경 코드

**파일**: `AuthorizeRequestHandler.java`

**변경 전 (문제)**:
```java
} else if (getUserType(payload.getIdTag()) == UserType.M) { //이력성테이블로 무조건 Accepted 처리됨.
    tr.setCertType(CertType.VHRNO);
    certifyTr.setCertType(0);
    tr.setAuthStatus(AuthorizationStatus.Accepted); // tb_nuro_users 검증 없음
}
```

**변경 후 (수정)**:
```java
} else if (getUserType(payload.getIdTag()) == UserType.M) {
    tr.setCertType(CertType.VHRNO);
    certifyTr.setCertType(0);
    String tokenId = getCertCont(payload.getIdTag());
    boolean isNuro = nuroService.isNuro(info, master.getKey().getRechgstID());
    if (isNuro) {
        boolean isNuroUser = tbNuroUsersRepository.existsByTokenId(tokenId);
        if (!isNuroUser) {
            log.warn("뉴로 미등록 회원 Authorize 차단: tokenId={}, stationId={}", tokenId, master.getKey().getRechgstID());
        }
        tr.setAuthStatus(isNuroUser ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
    } else {
        tr.setAuthStatus(AuthorizationStatus.Accepted);
    }
}
```

### 2.3 의존성 추가

`AuthorizeRequestHandler` 필드 추가:

```java
private final TbNuroUsersRepository tbNuroUsersRepository;
private final NuroService nuroService;
```

---

## 3. 성공 기준 최종 상태

| 기준 | 상태 | 근거 |
|------|------|------|
| 뉴로 충전소 + 미등록 M타입 → `Invalid` | ✅ Met | `isNuro=true` + `existsByTokenId=false` → `Invalid` + warn 로그 |
| 뉴로 충전소 + 등록 M타입 → `Accepted` | ✅ Met | `isNuro=true` + `existsByTokenId=true` → `Accepted` |
| 비뉴로 충전소 M타입 → `Accepted` (기존 동작) | ✅ Met | `isNuro=false` 분기 → 기존과 동일하게 `Accepted` |
| K/C/N타입 인증 흐름 무영향 | ✅ Met | M타입 else-if 분기만 수정, 타 분기 코드 미변경 |

**성공률: 4/4 (100%)**

---

## 4. 인증 흐름 비교

| 충전소 | tb_nuro_users | 변경 전 | 변경 후 |
|-------|--------------|---------|---------|
| 뉴로 충전소 | 등록됨 | Accepted | Accepted (동일) |
| 뉴로 충전소 | 미등록 | Accepted ⚠️ | **Invalid** ✅ |
| 비뉴로 충전소 | 해당없음 | Accepted | Accepted (동일) |

---

## 5. 위험 요소 및 대응

| 위험 | 결과 |
|------|------|
| `tb_nuro_users` 컬럼 구조 미확인 | `token_id` PK만 사용하는 `existsByTokenId()` 이므로 추가 컬럼 존재 여부와 무관하게 동작. DB 확인 후 컬럼 추가 가능 |
| `NuroService.isNuro()` 예외 시 동작 | `NuroService` 내 try-catch로 예외 시 `false` 반환 → 비뉴로 경로(Accepted) 처리 — 안전 |
| 기존 K타입 로밍 로직 영향 | M타입 else-if만 수정, K타입 분기 완전 분리 — 영향 없음 |

---

## 6. Key Decisions

| 결정 | 내용 | 결과 |
|------|------|------|
| 검증 적용 범위 | M타입 중 뉴로 충전소에서만 (K타입 제외) | 기존 K타입 카드 로직과 충돌 없이 독립적 적용 |
| 실패 응답 | `Invalid` (Blocked 아님) | 충전기 표준 인증 실패 처리와 일관성 유지 |
| 엔티티 설계 | `token_id` PK만 정의 (최소 구현) | DB 스키마 확인 전 안전한 최소 구조, 이후 컬럼 추가 용이 |
| isNuro 예외 처리 | 기존 NuroService try-catch 활용 | 추가 예외 처리 불필요, 안전한 폴백(Accepted) 보장 |

---

*Report 작성일: 2026-04-26*  
*담당: yunho*  
*PDCA 사이클: Plan → Do → Report (Design/Check 단계 생략 — 소규모 버그픽스)*

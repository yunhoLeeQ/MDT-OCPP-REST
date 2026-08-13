# Plan: fix-authorize-nuro-user-check

> Authorize 단계에서 뉴로모빌리티 충전소의 M타입 사용자를 `tb_nuro_users` 테이블로 검증해 미등록 사용자 인증 허용 문제 수정

---

## Executive Summary

| 관점 | 내용 |
|------|------|
| **Problem** | 뉴로모빌리티 충전소에서 `UserType.M`(회원) 인증 시 `tb_nuro_users`에 등록되지 않은 사용자도 무조건 `Accepted` 처리되어 충전이 허용되는 문제 |
| **Solution** | `AuthorizeRequestHandler`의 M타입 분기에서 `NuroService.isNuro()` 체크 후 뉴로 충전소라면 `tb_nuro_users` 존재 여부를 추가 검증 |
| **Functional UX Effect** | 뉴로 미등록 회원 태깅 시 Authorize 단계에서 즉시 `Invalid` 응답 → 충전기 화면 전환 없이 인증 실패 안내 |
| **Core Value** | 뉴로모빌리티 충전소의 회원 인증 정확도 확보, 미등록 사용자의 잘못된 충전 허용 방지 |

---

## Context Anchor

| 항목 | 내용 |
|------|------|
| **WHY** | `UserType.M` 분기는 이력성 테이블 기록 목적으로 무조건 Accepted 처리되어 있으나, 뉴로모빌리티 충전소는 자체 회원 테이블(`tb_nuro_users`)에 등록된 사용자만 허용해야 함 |
| **WHO** | `tb_nuro_users`에 미등록된 상태로 뉴로모빌리티 충전소에서 M타입 idTag로 인증 시도하는 사용자 |
| **RISK** | `NuroService.isNuro()` DB 조회 실패 시 예외 처리 필요, `tb_nuro_users` 엔티티 신규 생성 필요 |
| **SUCCESS** | 뉴로 충전소에서 미등록 M타입 → Invalid, 등록 M타입 → Accepted, 비뉴로 충전소 M타입 → 기존과 동일(Accepted) |
| **SCOPE** | `AuthorizeRequestHandler.java` 수정 + `TbNuroUsers` 엔티티 신규 + `TbNuroUsersRepository` 신규 |

---

## 1. 장애 배경 및 요구사항

### 1.1 발생 상황

- **카드 유형**: M타입 (회원 앱 로그인 사용자, idTag = `M{token_id}`)
- **충전소**: 뉴로모빌리티 운영 충전소 (`company_name = '뉴로모빌리티'`)
- **조건**: `tb_users`에는 존재하지만 `tb_nuro_users`에는 미등록된 사용자
- **흐름**:
  1. 충전기 → `Authorize(idTag: M{token_id})` → 서버
  2. M타입 분기 진입 → `cert = new CsmsCert()` (이미 생성됨)
  3. `tr.setAuthStatus(AuthorizationStatus.Accepted)` — **tb_nuro_users 검증 없이 무조건 Accepted**
  4. 충전기: Authorize Accepted → 화면 전환 (충전 준비)
  5. 실제로는 뉴로 미등록 사용자 → 이후 단계에서 문제 발생

### 1.2 현재 코드 문제

**위치**: `AuthorizeRequestHandler.java:130-133`

```java
// 현재 (문제)
} else if (getUserType(payload.getIdTag()) == UserType.M) { //이력성테이블로 무조건 Accepted 처리됨.
    tr.setCertType(CertType.VHRNO);
    certifyTr.setCertType(0);
    tr.setAuthStatus(AuthorizationStatus.Accepted); // tb_nuro_users 검증 없음
}
```

뉴로 충전소 여부나 `tb_nuro_users` 등록 여부 무관하게 M타입이면 항상 Accepted.

---

## 2. 근본 원인 분석

### 현재 M타입 처리 흐름

| 조건 | 현재 응답 | 기대 응답 |
|------|----------|----------|
| 뉴로 충전소 + tb_nuro_users 등록 | Accepted | Accepted (동일) |
| 뉴로 충전소 + tb_nuro_users 미등록 | Accepted ⚠️ | **Invalid** ✅ |
| 비뉴로 충전소 | Accepted | Accepted (동일) |

### 관련 컴포넌트

| 컴포넌트 | 역할 |
|---------|------|
| `NuroService.isNuro()` | `chargeStationRepository.countNuroStationByStationId()`로 뉴로 충전소 여부 판별 |
| `TbUsers` (`token_id` PK) | M타입 사용자 기본 정보 |
| `tb_nuro_users` | 뉴로모빌리티 등록 회원 — `token_id`로 `tb_users`와 조인 |

---

## 3. 수정 요구사항

### 필수 (Must)

| ID | 요구사항 |
|----|----------|
| R1 | M타입 idTag 처리 시 `NuroService.isNuro()`로 뉴로 충전소 여부 판별 |
| R2 | 뉴로 충전소인 경우 `tb_nuro_users.token_id` 존재 여부 조회 |
| R3 | `tb_nuro_users` 미등록 사용자 → `AuthorizationStatus.Invalid` 응답 |
| R4 | `tb_nuro_users` 등록 사용자 → `AuthorizationStatus.Accepted` 응답 |
| R5 | 비뉴로 충전소 M타입 → 기존 `Accepted` 동작 유지 |
| R6 | `TbNuroUsers` JPA 엔티티 및 `TbNuroUsersRepository` 신규 생성 |

### 선택 (Should)

| ID | 요구사항 |
|----|----------|
| R7 | 뉴로 미등록으로 Invalid 처리된 경우 명확한 로그 출력 |

---

## 4. 설계 방향

### 수정 내용

**신규 파일 2개 + 기존 파일 1개 수정**

#### 4.1 TbNuroUsers 엔티티 (신규)

```java
@Entity
@Table(name = "tb_nuro_users")
public class TbNuroUsers {
    @Id
    @Column(name = "token_id")
    private String tokenId;
    // 추가 컬럼은 DB 확인 후 보완
}
```

#### 4.2 TbNuroUsersRepository (신규)

```java
public interface TbNuroUsersRepository extends JpaRepository<TbNuroUsers, String> {
    boolean existsByTokenId(String tokenId);
}
```

#### 4.3 AuthorizeRequestHandler M타입 분기 수정

```java
// 변경 후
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

### 동작 비교

| 충전소 | tb_nuro_users | 변경 전 | 변경 후 |
|-------|--------------|---------|---------|
| 뉴로 충전소 | 등록됨 | Accepted | Accepted (동일) |
| 뉴로 충전소 | 미등록 | Accepted ⚠️ | **Invalid** ✅ |
| 비뉴로 충전소 | 해당없음 | Accepted | Accepted (동일) |

---

## 5. 수정 파일 목록

| 파일 | 변경 유형 | 내용 |
|------|----------|------|
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/TbNuroUsers.java` | 신규 생성 | JPA 엔티티 |
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/TbNuroUsersRepository.java` | 신규 생성 | `existsByTokenId()` 메서드 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java` | 수정 | M타입 분기에 뉴로 검증 추가, `NuroService` + `TbNuroUsersRepository` 의존성 주입 |

---

## 6. 성공 기준

| 기준 | 검증 방법 |
|------|----------|
| 뉴로 충전소에서 미등록 M타입 Authorize → `Invalid` | 로그 확인 (`authStatus = Invalid`, warn 로그 출력) |
| 뉴로 충전소에서 등록 M타입 Authorize → `Accepted` | 로그 확인 (`authStatus = Accepted`) |
| 비뉴로 충전소 M타입 Authorize → `Accepted` (기존 동작 유지) | 로그 확인 |
| K타입, C타입, N타입 인증 흐름 무영향 | 기존 동작 회귀 확인 |

---

## 7. 위험 요소

| 위험 | 대응 |
|------|------|
| `tb_nuro_users` 테이블 컬럼 구조가 `token_id` 단일 PK가 아닐 수 있음 | DB 스키마 직접 확인 후 엔티티 보완 |
| `NuroService.isNuro()` DB 조회 예외 발생 시 false 반환 → 비뉴로 경로로 처리됨 (기존 동작 유지, 안전) | NuroService 내 try-catch 이미 존재 |
| `romingReturn` 동시 요청 race condition | 기존 리스크, 이번 수정 범위 외 |

---

*Plan 작성일: 2026-04-26*  
*담당: yunho*

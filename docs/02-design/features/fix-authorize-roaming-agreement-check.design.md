# fix-authorize-roaming-agreement-check Design Document

> **Summary**: OCPP Authorize K타입 비멤버십 카드의 로밍 협약(tb_member_roaming_date) 유효성 검증 추가
>
> **Project**: mdt-ocpp-rest
> **Author**: yunho
> **Date**: 2026-04-24
> **Status**: Draft
> **Planning Doc**: [fix-authorize-roaming-agreement-check.plan.md](../01-plan/features/fix-authorize-roaming-agreement-check.plan.md)

---

## Context Anchor

| 항목 | 내용 |
|------|------|
| **WHY** | `tb_user_auth` 존재 여부만으로 Accepted 판단하여 로밍 협약 없는 station에서 OCPP Authorize/DT Authorize 결과가 불일치하는 장애 발생 |
| **WHO** | `tb_user_auth`에 등록됐지만 해당 station의 company와 로밍 협약(`tb_member_roaming_date`)이 없는 K타입 비멤버십 카드 사용자 |
| **RISK** | `ChargeStation` 조회 실패 시 fallback 정책 결정 필요 (null-safe 처리), `romingReturn` 인스턴스 필드 race condition은 이번 범위 외 |
| **SUCCESS** | 로밍 협약 없는 K타입 카드 → OCPP Authorize `Invalid`, DT Authorize 미호출; 협약 있는 카드 → 기존과 동일하게 `Accepted` |
| **SCOPE** | `AuthorizeRequestHandler.java` 단일 파일 수정, `ChargeStationRepository` + `TbRoamingDateRepository` 주입 추가 |

---

## 1. Overview

### 1.1 Design Goals

- OCPP Authorize와 DT Authorize의 K타입 비멤버십 카드 인증 기준을 일치시킨다
- `tb_member_roaming_date` (businessId + companyId + 날짜 범위) 조회 결과로 Accepted/Invalid 판단
- 기존 멤버십 카드 흐름, 타 UserType 흐름에 영향 없이 최소 변경

### 1.2 Design Principles

- **Minimal Change**: 1개 파일 수정, 신규 파일 없음
- **Consistency**: DT Authorize와 동일한 `tb_member_roaming_date` 조회 쿼리 활용
- **Null-safe Fallback**: `ChargeStation` null 시 Invalid (충전 불가) — 정책적으로 안전한 방향

---

## 2. Architecture

### 2.0 Architecture Comparison

| 기준 | Option A: 인라인 추가 (선택) | Option B: Private 헬퍼 | Option C: 별도 서비스 |
|------|:-:|:-:|:-:|
| **신규 파일** | 0 | 0 | 1 |
| **수정 파일** | 1 | 1 | 1 |
| **복잡도** | Low | Low | Medium |
| **재사용성** | 낮음 | 중간 | 높음 |
| **노력** | Low | Low | Medium |
| **위험** | Low | Low | Low |

**선택**: Option A — 인라인 추가  
**이유**: 단일 버그픽스 범위, 기존 코드 패턴과 일치, DT Authorize의 동일 조회 패턴 재현

### 2.1 호출 흐름

```
충전기
  │
  ▼
AuthorizeRequestHandler.handleMessage()
  │
  ├─ [K타입 비멤버십 (tokenId == null)]
  │   │
  │   ├─ kmeLocalAuthorize()  → romingReturn=0, businessCode 세팅
  │   │   └─ [성공] ─────────────────────────────────────┐
  │   │                                                  │
  │   └─ kmeGlobalAuthorize() → romingReturn=1,2,3      │
  │       └─ [성공/실패] → Invalid                       │
  │                                                      ▼
  │                                          chargeStationRepository
  │                                          .findByStationId(rechgstId)
  │                                                      │
  │                                          tbroamingDateRepository
  │                                          .findFirstByBusinessIdAndCompanyIdAndDate()
  │                                                      │
  │                                          isPresent() → true  → Accepted
  │                                                      │
  │                                          isPresent() → false → Invalid
  │
  └─ [K타입 멤버십 (tokenId != null)] → 기존 흐름 유지 (변경 없음)
```

### 2.2 Dependencies

| 컴포넌트 | 의존 대상 | 목적 |
|----------|-----------|------|
| `AuthorizeRequestHandler` | `ChargeStationRepository` (신규 주입) | rechgstId → companyId 변환 |
| `AuthorizeRequestHandler` | `TbRoamingDateRepository` (신규 주입) | businessId + companyId 로밍 협약 조회 |
| `AuthorizeRequestHandler` | `TbUserAuthRepository` (기존) | 카드 businessCode 조회 (변경 없음) |

---

## 3. 변경 상세

### 3.1 변경 파일

**`AuthorizeRequestHandler.java`**

#### 3.1.1 주입 추가 (필드 선언부)

```java
// 기존
private final TbUserAuthRepository tbUserAuthRepository;
private final TbMembershipCardRepository tbMembershipCardRepository;
private final TbPaymentStatusRepository tbPaymentStatusRepository;

// 수정 후 (추가)
private final TbUserAuthRepository tbUserAuthRepository;
private final TbMembershipCardRepository tbMembershipCardRepository;
private final TbPaymentStatusRepository tbPaymentStatusRepository;
private final ChargeStationRepository chargeStationRepository;       // 신규
private final TbRoamingDateRepository tbroamingDateRepository;       // 신규
```

#### 3.1.2 K타입 비멤버십 else 브랜치 수정 (L154-156)

```java
// 변경 전
} else {
    tr.setAuthStatus(romingReturn == 0 ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
}

// 변경 후
} else {
    if (romingReturn == 0) {
        ChargeStation chargeStation = chargeStationRepository
                .findByStationId(master.getKey().getRechgstID()).orElse(null);
        boolean hasRoamingAgreement = false;
        if (chargeStation != null) {
            hasRoamingAgreement = tbroamingDateRepository
                    .findFirstByBusinessIdAndCompanyIdAndDate(
                            businessCode, chargeStation.getCompanyID(), ServerConfig.now())
                    .isPresent();
        }
        info.addHandlerProgressInfo("로밍 협약 검증[tb_member_roaming_date]",
                "businessCode=" + businessCode
                + ", companyId=" + (chargeStation != null ? chargeStation.getCompanyID() : "null")
                + ", result=" + hasRoamingAgreement);
        tr.setAuthStatus(hasRoamingAgreement ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
    } else {
        tr.setAuthStatus(AuthorizationStatus.Invalid);
    }
}
```

### 3.2 변경 전후 동작 비교

| 카드 상태 | romingReturn | tb_member_roaming_date | 변경 전 | 변경 후 |
|-----------|:-----------:|:----------------------:|:-------:|:-------:|
| tb_user_auth 존재 + 로밍 협약 있음 | 0 | 존재 | Accepted | **Accepted** ✅ |
| tb_user_auth 존재 + 로밍 협약 없음 | 0 | 미존재 | Accepted ⚠️ | **Invalid** ✅ |
| tb_user_auth 없음 + 환경부 등록 | 1 | — | Invalid | **Invalid** ✅ |
| 환경부 미등록 | 2 or 3 | — | Invalid | **Invalid** ✅ |
| 멤버십 카드 (tokenId != null) | — | — | 별도 브랜치 | **변경 없음** ✅ |
| ChargeStation null | 0 | — | Accepted ⚠️ | **Invalid** ✅ (fallback) |

### 3.3 로그 출력 예시

**성공 케이스 (로밍 협약 있음)**:
```json
{
  "로밍 협약 검증[tb_member_roaming_date]": "businessCode=AA, companyId=73, result=true",
  "이력 저장[TB_AUTH_TR]": { "authStatus": "Accepted" }
}
```

**실패 케이스 (로밍 협약 없음)**:
```json
{
  "로밍 협약 검증[tb_member_roaming_date]": "businessCode=AA, companyId=73, result=false",
  "이력 저장[TB_AUTH_TR]": { "authStatus": "Invalid" }
}
```

---

## 4. DB 참조

### 4.1 tb_member_roaming_date 조회 쿼리

`TbRoamingDateRepository.findFirstByBusinessIdAndCompanyIdAndDate()` (기존 쿼리 재사용):

```sql
SELECT * FROM tb_member_roaming_date m
WHERE m.business_id = :businessId
  AND m.company_id  = :companyId
  AND :date BETWEEN m.start_date AND m.end_date
LIMIT 1
```

- `businessId`: `tb_user_auth.business_id` (kmeLocalAuthorize 성공 시 `businessCode`에 세팅)
- `companyId`: `chargestation.companyid` (ChargeStationRepository 조회)
- `date`: `ServerConfig.now()` (현재 시각)

### 4.2 테이블 관계

```
K타입 카드 태깅
  │
  ├─ tb_user_auth (card_no → business_id)
  │       business_id ──┐
  │                     │
  └─ chargestation      │
         companyid ─────┤
                        ▼
               tb_member_roaming_date
               (business_id + company_id + date_range)
```

---

## 5. 오류 처리

| 상황 | 처리 방식 | 이유 |
|------|-----------|------|
| `chargeStation == null` | `Invalid` | 존재하지 않는 충전소 → 인증 불가 |
| `tb_member_roaming_date` 결과 없음 | `Invalid` | 로밍 협약 없음 → 충전 불가 |
| `tbroamingDateRepository` 예외 | 예외 버블링 (기존 패턴 유지) | 상위 핸들러에서 처리 |

---

## 6. 보안 고려사항

- 읽기 전용 DB 조회만 추가 — 데이터 변경 없음
- `businessCode`는 `kmeLocalAuthorize` 성공 경로에서만 사용 — 빈 문자열 입력 불가

---

## 7. 테스트 계획

### 7.1 검증 시나리오 (로그 기반)

| # | 카드 상태 | 예상 로그 항목 | 예상 authStatus |
|---|-----------|---------------|:---------------:|
| T1 | K타입 + tb_user_auth 존재 + 로밍 협약 있음 | `result=true` | `Accepted` |
| T2 | K타입 + tb_user_auth 존재 + 로밍 협약 없음 (오늘 이슈 케이스) | `result=false` | `Invalid` |
| T3 | K타입 + tb_user_auth 없음 (romingReturn=1,2,3) | `로밍 협약 검증` 항목 없음 | `Invalid` |
| T4 | K타입 멤버십 (tokenId != null) | `로밍 협약 검증` 항목 없음 | `Accepted`/`Blocked` (기존) |
| T5 | C타입 / M타입 / N타입 | `로밍 협약 검증` 항목 없음 | 기존과 동일 |
| T6 | chargeStation null 케이스 | `companyId=null, result=false` | `Invalid` |

### 7.2 검증 방법

운영/테스트 서버 배포 후 `handlerProgresses`의 `로밍 협약 검증[tb_member_roaming_date]` 항목으로 확인.

---

## 8. 구현 가이드

### 8.1 수정 파일 목록

| 파일 | 변경 유형 | 변경 라인 수 |
|------|-----------|:----------:|
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java` | 수정 | ~15 |

### 8.2 구현 순서

1. [ ] `AuthorizeRequestHandler` 필드에 `ChargeStationRepository`, `TbRoamingDateRepository` 추가
2. [ ] K타입 비멤버십 else 브랜치 로직 교체 (§3.1.2)
3. [ ] 빌드 확인
4. [ ] 로그 검증 (T1~T6)

### 8.3 Session Guide

| 모듈 | Scope Key | 설명 | 예상 Turn |
|------|-----------|------|:---------:|
| 단일 수정 | `module-1` | AuthorizeRequestHandler 필드 주입 + else 브랜치 교체 | 3-5 |

단일 세션으로 완료 가능한 규모.

---

## Version History

| 버전 | 날짜 | 변경 내용 | 작성자 |
|------|------|----------|--------|
| 0.1 | 2026-04-24 | 초안 작성 | yunho |

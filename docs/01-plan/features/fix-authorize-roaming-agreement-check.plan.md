# Plan: fix-authorize-roaming-agreement-check

> **Summary**: OCPP Authorize에서 K타입 카드의 로밍 협약(tb_member_roaming_date) 유효성 검증 추가
>
> **Project**: mdt-ocpp-rest
> **Author**: yunho
> **Date**: 2026-04-24
> **Status**: Draft

---

## Executive Summary

| 관점 | 내용 |
|------|------|
| **Problem** | `tb_user_auth` 등록 카드(romingReturn=0)가 OCPP Authorize에서 Accepted 처리되지만, station의 `companyId`와 카드의 `businessId` 간 로밍 협약이 `tb_member_roaming_date`에 없으면 DT Authorize에서 Rejected되어 인증 결과가 불일치함 |
| **Solution** | `AuthorizeRequestHandler`에서 `kmeLocalAuthorize` 성공 후 `tb_member_roaming_date`(businessId + companyId + 날짜 범위) 존재 여부를 추가 검증 — DT Authorize와 동일 기준 적용 |
| **Functional UX Effect** | 로밍 협약 없는 station에서 K타입 카드 태깅 시 OCPP Authorize 단계에서 즉시 Invalid → 충전기 화면 전환 없이 인증 실패 안내 |
| **Core Value** | OCPP Authorize ↔ DT Authorize 인증 결과 일관성 확보, 잘못된 화면 전환 후 거부로 인한 사용자 혼란 방지 |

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

## 1. 배경 및 현황

### 1.1 발생 상황

- **발생일**: 2026-04-24
- **카드**: `K1098125100082588` (K타입, 비멤버십)
- **충전소**: `NUROM042` (company_id = 73, 뉴로모빌리티)
- **실제 흐름**:
  1. `kmeLocalAuthorize` 성공 → `romingReturn = 0`, `businessCode` 세팅
  2. `kmeGlobalAuthorize` 미호출 (단락 평가)
  3. 현재 조건 `romingReturn == 0 → Accepted` 응답
  4. 충전기 → 화면 전환 후 `DataTransfer(Authorize)` 전송
  5. DT Authorize: `businessId + companyId(73)` 로 `tb_member_roaming_date` 조회 → **null** → `Rejected`
  6. 결과 불일치

### 1.2 이전 수정과의 관계

이전 수정(`fix-authorize-roaming-check`, 2026-04-22)은 **`romingReturn == 1`** (환경부 API에만 등록) 케이스를 Invalid로 처리하는 수정이었음. 이번 이슈는 **`romingReturn == 0`** (tb_user_auth 등록) 케이스에서 company 단위 로밍 협약이 없는 경우로, 별개의 버그임.

### 1.3 검증 기준 불일치 비교

| 검증 항목 | OCPP Authorize (현재) | DT Authorize | 일치 여부 |
|-----------|----------------------|--------------|-----------|
| `tb_user_auth` 존재 | ✅ 확인 | ✅ 확인 | ✅ |
| `tb_member_roaming_date` (businessId + companyId) | ❌ 미확인 | ✅ 확인 | ❌ |
| `tb_member_roaming_price` | ❌ 미확인 | ✅ 확인 | ❌ |

---

## 2. 수정 요구사항

### 2.1 필수 (Must)

| ID | 요구사항 | 우선순위 |
|----|----------|----------|
| FR-01 | K타입 비멤버십 카드 + `romingReturn == 0` 조건에서 `tb_member_roaming_date`(businessId + companyId + 날짜) 존재 시에만 `Accepted` | High |
| FR-02 | `tb_member_roaming_date` 미존재 시 `Invalid` 응답 | High |
| FR-03 | K타입 멤버십 카드(`tokenId != null`) 처리 흐름 무변경 | High |
| FR-04 | 기존 로밍 협약 있는 카드 `Accepted` 동작 유지 | High |
| FR-05 | `ChargeStation` 조회 실패(`null`) 시 `Invalid` fallback 처리 | Medium |

### 2.2 비기능

| 항목 | 기준 |
|------|------|
| 성능 | `ChargeStation` 조회 1회 추가 (기존 DT Authorize와 동일 수준) |
| 로그 | `handlerProgressInfo`에 검증 결과 기록 |

---

## 3. 범위 (Scope)

### 3.1 포함

- `AuthorizeRequestHandler.java` 수정
  - `ChargeStationRepository` 필드 주입 추가
  - `TbRoamingDateRepository` 필드 주입 추가
  - K타입 비멤버십 else 브랜치 로밍 협약 검증 로직 추가

### 3.2 제외

- `DT Authorize` 로직 변경 없음 (기준 코드로 참조만)
- `romingReturn` 인스턴스 필드 race condition 수정 (별도 이슈)
- `tb_member_roaming_price` 조회까지는 포함하지 않음 (date 존재 여부로 협약 판단)

---

## 4. 설계 방향

### 4.1 수정 위치

**파일**: `AuthorizeRequestHandler.java` (K타입 비멤버십 else 브랜치)

```java
// 현재 (이전 수정 결과)
} else {
    tr.setAuthStatus(romingReturn == 0 ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
}

// 수정 후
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
                "businessCode=" + businessCode + ", companyId=" + (chargeStation != null ? chargeStation.getCompanyID() : "null")
                + ", result=" + hasRoamingAgreement);
        tr.setAuthStatus(hasRoamingAgreement ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
    } else {
        tr.setAuthStatus(AuthorizationStatus.Invalid);
    }
}
```

### 4.2 동작 비교

| 카드 상태 | romingReturn | tb_member_roaming_date | 수정 전 | 수정 후 |
|-----------|-------------|------------------------|---------|---------|
| tb_user_auth 존재 + 로밍 협약 있음 | 0 | 존재 | Accepted | Accepted ✅ |
| tb_user_auth 존재 + 로밍 협약 없음 | 0 | 미존재 | Accepted ⚠️ | **Invalid** ✅ |
| tb_user_auth 없음 + 환경부 등록 | 1 | — | Invalid (이전 수정) | Invalid ✅ |
| 환경부 미등록 | 2 or 3 | — | Invalid | Invalid ✅ |
| 멤버십 카드 (tokenId != null) | — | — | 별도 브랜치 | 변경 없음 ✅ |

### 4.3 주입 추가 목록

| Bean | 이미 주입됨? | 조치 |
|------|-------------|------|
| `ChargeStationRepository` | ❌ | `@RequiredArgsConstructor` 필드 추가 |
| `TbRoamingDateRepository` | ❌ | `@RequiredArgsConstructor` 필드 추가 |

---

## 5. 영향 분석

### 5.1 변경 리소스

| 리소스 | 유형 | 변경 내용 |
|--------|------|----------|
| `AuthorizeRequestHandler.java` | Java Service | K타입 비멤버십 else 브랜치 로밍 협약 검증 추가 |

### 5.2 기존 소비자 (영향 없음)

| 리소스 | 영향 |
|--------|------|
| `tb_member_roaming_date` 테이블 | 읽기 전용 추가 조회, 기존 데이터 변경 없음 |
| `chargestation` 테이블 | 읽기 전용 추가 조회, 기존 데이터 변경 없음 |
| C타입, M타입, N타입 Authorize | 코드 경로 미통과, 무영향 |
| K타입 멤버십 카드 (`tokenId != null`) | `if` 분기에서 처리, else 브랜치 미진입, 무영향 |

---

## 6. 성공 기준

| 기준 | 검증 방법 |
|------|----------|
| 로밍 협약 없는 K타입 비멤버십 카드 → `Invalid` 응답 | 로그 `authStatus = Invalid` + `로밍 협약 검증[tb_member_roaming_date]` 항목 확인 |
| 로밍 협약 있는 K타입 비멤버십 카드 → `Accepted` 응답 유지 | 로그 `authStatus = Accepted` 확인 |
| 멤버십 카드(모던텍/뉴로) 인증 흐름 무영향 | 기존 동작 회귀 없음 |
| `chargeStation null` 케이스 → `Invalid` fallback | 예외 없이 Invalid 응답 확인 |
| DT Authorize 불일치 현상 미발생 | OCPP Authorize Invalid → DT Authorize 미호출 확인 |

---

## 7. 위험 요소

| 위험 | 영향 | 대응 |
|------|------|------|
| `ChargeStation` 조회 실패(`null`) | `NullPointerException` 가능 | `orElse(null)` + null 체크 후 `Invalid` fallback |
| `businessCode` 빈 문자열 | `tb_member_roaming_date` 조회 결과 항상 null | `kmeLocalAuthorize` 성공(romingReturn=0) 경로에서만 진입하므로 `businessCode`는 반드시 세팅됨 |
| `romingReturn` 인스턴스 필드 race condition | 동시 요청 시 businessCode 값 오염 가능 | 이번 범위 외, 별도 리팩토링 이슈 |
| `tb_member_roaming_date` 날짜 범위 경계 | 오늘 날짜가 start_date/end_date 경계에 걸리는 케이스 | DB 데이터 문제, 코드 수정 범위 외 |

---

## 8. 수정 파일 목록

| 파일 | 수정 내용 |
|------|----------|
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java` | `ChargeStationRepository`, `TbRoamingDateRepository` 주입 추가; K타입 비멤버십 else 브랜치 로밍 협약 검증 로직 추가 |

---

## 9. Next Steps

1. [ ] Design 문서 작성 (`fix-authorize-roaming-agreement-check.design.md`)
2. [ ] 구현
3. [ ] 운영 로그 검증

---

*Plan 작성일: 2026-04-24*
*담당: yunho*

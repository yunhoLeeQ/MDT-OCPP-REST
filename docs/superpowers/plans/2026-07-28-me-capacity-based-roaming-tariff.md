# Environment Ministry Capacity-Based Roaming Tariff Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 외부 환경부 로밍 K 카드의 인증 시 충전기 커넥터 정격 용량에 맞는 환경부 단가를 결정적으로 선택하고, 승인 단가 스냅샷을 충전 시작·진행·종료·환경부 거래 전송까지 일관되게 적용한다.

**Architecture:** 기존 OCPP/DataTransfer 프로토콜은 유지하고, `service.roaming` 패키지에 카드 판별·단가 결정·스냅샷 상태·금액 계산을 분리한다. MOG의 `h_certify`를 거래 단가 스냅샷 원장으로 확장하고, MS의 충전 진행·완료 이력에는 충전기 보고 단가와 서버 적용 단가 및 계산 금액을 별도 저장한다. 단가 기준정보는 DB를 단일 원천으로 사용하며, 환경부 API 클라이언트와 런타임 인증키 캐시는 요청 간 상태를 공유하지 않도록 구성한다.

**Tech Stack:** Java 11 source compatibility, Spring Boot 2.7.5, Spring Data JPA, MySQL, Gradle Wrapper, JUnit 5, Mockito, MockRestServiceServer, AssertJ.

## Global Constraints

- 이 문서는 [확정 요구사항 명세](../specs/me-capacity-based-roaming-tariff-spec.md)를 구현 기준으로 사용한다.
- 구현 시작 시 `superpowers:using-git-worktrees`로 격리된 작업 공간을 만들고, 현재 작업 트리의 사용자 변경을 먼저 커밋하거나 별도로 보존한다.
- 현재 작업 트리에 이미 변경된 `application.yml`과 핵심 핸들러 파일이 있으므로 덮어쓰지 말고 변경 기준 커밋과 차이를 먼저 확인한다.
- 소스 호환성은 Java 11로 유지한다. 로컬 Gradle 실행은 설치된 JDK 17을 사용한다.
- OCPP `Authorize`, `StartTransaction`, `StopTransaction` 메시지 스키마와 DataTransfer `Authorize`의 기존 응답 필드명은 변경하지 않는다.
- 신규 환경부 단가를 Java 상수 또는 `application.yml`에 중복 저장하지 않는다. 운영 단가는 `tb_member_roaming_price`만을 기준으로 한다.
- 금액·단가·충전량 계산에는 `BigDecimal`을 사용하고, 최종 원화 금액에만 `RoundingMode.FLOOR`를 한 번 적용한다.
- MOG와 MS는 서로 다른 트랜잭션 관리자이므로 하나의 분산 트랜잭션으로 묶지 않는다. 각 DB 저장은 멱등 키와 보상 상태 전이로 복구 가능해야 한다.
- 카드번호, `idTag`, 인증키, DB/API 비밀정보는 로그와 테스트 픽스처에 평문으로 남기지 않는다.
- DB 변경은 애플리케이션 배포 전에 백업, 사전 검증, 정방향 스크립트, 사후 검증 순으로 수행한다. Hibernate DDL 자동 생성을 사용하지 않는다.

### 실행 전 확정 게이트

아래 항목은 코드에서 확인되지 않아 명세의 가정을 그대로 적용한다. 담당자가 다른 값을 확정하면 Task 1 전에 명세와 이 계획을 함께 수정한다.

| 계획 가정 | 기본 적용값 | 근거 |
|---|---|---|
| P-001 | `1~29kW=295.0`, `30~49kW=307.2`, `50~99kW=325.6`, `100~199kW=348.4`, `200kW 이상=393.1` | A-001 |
| P-002 | 단위는 부가세 포함 원/kWh | A-002 |
| P-003 | 활성 내부 멤버십 K 카드는 기존 회원 단가를 유지하고 외부 로밍 K 카드만 신규 단가 적용 | A-003 |
| P-004 | 고객 청구 단가는 `ROAMING_PRICE` | A-004 |
| P-005 | 서버 승인 단가가 권위 값이며 진행 중 거래에는 고정 | A-005, A-007 |
| P-006 | 모든 구간 금액을 합산한 뒤 원 미만 절사 | A-006 |
| P-007 | 환경부 `/trade` 실패는 종료 응답과 분리해 `FAILED`로 기록하고 자동 재시도하지 않음 | A-009 |
| P-008 | `/trade.pow`는 현재 인터페이스와 같이 정수 Wh, `/trade.mon`은 절사된 정수 원으로 전송 | 현재 DTO 주석과 코드에서 추론 |
| P-009 | `/trade.bprice`, `tbprice`, `bmon`은 이번 변경에서 새 값을 채우지 않고 현재 호환 동작을 유지 | 담당자 확인 항목 12 |
| P-010 | 환경부 API 운영 URL은 HTTPS를 사용하며, HTTP는 명시적으로 허용한 비운영 프로필에서만 사용 | REQ-059 |

### 공통 실행 환경

모든 Gradle 명령 전에 같은 PowerShell 세션에서 다음을 실행한다.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Amazon Corretto\jdk17.0.18_9'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat --version
```

예상 결과:

- JVM 항목이 Java 17을 가리킨다.
- 프로젝트의 `sourceCompatibility = '11'`은 유지된다.

## Current Behavior Baseline

- `DefaultChargerInitiatedDataTransferService.authorize(ReqHandleInfo<DataTransferRequest>)`는 외부 로밍 카드의 사업자·회사·시행 기간·충전기 용량을 조회하지만, 단가 쿼리가 `BETWEEN` 조건 뒤 `LIMIT 1`을 사용해 중복 구간을 검출하지 않는다.
- 같은 메서드는 선택 단가를 응답에만 싣고, 거래 ID와 연결된 불변 단가 스냅샷을 저장하지 않는다.
- `StartTranscationRequestHandler.handleMessage(ReqHandleInfo<StartTransactionRequest>)`는 K 카드의 최신 `h_certify` 행을 조건 검증 없이 갱신하며, 행이 없으면 null 접근이 발생할 수 있다.
- `DefaultChargerInitiatedDataTransferService.meterValues(ReqHandleInfo<DataTransferRequest>)`와 `OperRechgngHist.totalRechgAmt(List<OperRechgngHist>)`는 충전기 보고 단가와 `Double` 곱셈으로 금액을 계산한다.
- `StopTransactionRequestHandler.handleMessage(ReqHandleInfo<StopTransactionRequest>)`는 완료 이력의 시작·종료 단가를 `0`으로 저장하고, 동일 종료 요청이 재수신되면 완료 이력과 환경부 `/trade`를 중복 생성할 수 있다.
- `HandlerUtility`, `AuthorizeRequestHandler`, `MeRestApiClient`에는 Spring 싱글턴 요청 간에 공유되는 가변 필드가 있다.
- 자동화 테스트 소스셋과 `spring-boot-starter-test` 의존성이 없다.

## File Map

### 생성할 프로덕션 파일

| 경로 | 책임 |
|---|---|
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/IdTagProtector.java` | `idTag` 검증, 카드번호 추출, 마스킹 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingCardClassifier.java` | 내부 멤버십 K 카드와 외부 환경부 로밍 K 카드 판별 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/SensitiveDataSanitizer.java` | 구조화 로그의 민감 필드 마스킹 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffFailureReason.java` | 단가 승인 실패 사유 코드 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolution.java` | 단가 조회 결과 불변 값 객체 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolver.java` | 카드·충전기·협약·용량 구간의 결정적 단가 선택 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffStatus.java` | `AUTHORIZED`, `ACTIVE`, `COMPLETED`, `CANCELLED` 상태 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffProperties.java` | 승인 스냅샷 유효시간 설정 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffSessionService.java` | 인증 스냅샷 생성, 거래 바인딩, 완료 상태 전이 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountCalculator.java` | 구간 금액 합계와 최종 원 단위 절사 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountSummary.java` | 충전량·단가·미절사 금액·최종 원화 금액 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTradeStatus.java` | 환경부 거래 전송 상태 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingChargeCompletion.java` | 종료 저장 결과와 환경부 전송 명령 값 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingChargeCompletionService.java` | 완료 이력 멱등 생성과 전송 결과 기록 |
| `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeApiProperties.java` | 환경부 API URL·타임아웃·보호 통신 정책 |
| `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeRestClientConfig.java` | 환경부 전용 `RestTemplate` 구성 |
| `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/dto/MeAuthResult.java` | `/auth`의 상태 없는 파싱 결과 |
| `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/dto/MeTradeResult.java` | `/trade` 전송 결과 |

### 수정할 프로덕션 파일

| 경로 | 변경 |
|---|---|
| `build.gradle` | JUnit 5, Mockito, AssertJ, Spring 테스트 의존성 추가 |
| `src/main/resources/application.yml` | 스냅샷 TTL과 환경부 API 환경변수 설정 추가 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/sdk/OcppReqHandlerRegistry.java` | 요청 로그 마스킹 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/sdk/OcppResultHandlerRegistry.java` | 응답·오류 로그 마스킹 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/common/HandlerUtility.java` | 공유 가변 필드 제거, 커넥터별 인증키 캐시 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java` | 요청별 환경부 인증 결과 사용, 원문 카드 로그 제거 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java` | 새 인증키·충전기 유형 API 사용 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/StartTranscationRequestHandler.java` | 유효 단가 스냅샷 게이트와 시작 멱등성 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/StatusNotificationRequestHandler.java` | 요청별 충전기 유형 조회 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandler.java` | 스냅샷 기준 완료 금액과 `/trade` 멱등 처리 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferService.java` | 단가 resolver/session 사용과 진행 금액 계산 |
| `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/service/MeRestApiClient.java` | 상태 없는 주입형 클라이언트로 변경 |
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/TbRoamingPrice.java` | 단가 필드를 `BigDecimal`로 매핑 |
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/HCertify.java` | 승인 단가 스냅샷과 상태·버전 필드 추가 |
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/HChargeComplete.java` | 금액 정밀도와 환경부 전송 상태 필드 추가 |
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/TbRoamingDateRepository.java` | 시행 기간 중복 검출용 목록 조회 |
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/TbRoamingPriceRepository.java` | 용량 구간 중복 검출용 목록 조회 |
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/HCertifyRepository.java` | 잠금 기반 승인·활성 스냅샷 조회 |
| `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/HChargeCompleteRepository.java` | 거래별 완료 이력 멱등 조회 |
| `src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/StarttrTR.java` | 구조 유지, 테스트 픽스처 빌더 검증 |
| `src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/OperRechgngHist.java` | 보고 단가·적용 단가·구간 금액을 `BigDecimal`로 저장 |
| `src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/OperRechgHist.java` | 완료 금액·충전량·적용 단가를 `BigDecimal`로 저장 |
| `src/main/java/com/bnlsoft/ocpp/rest/ms_database/repository/StarttrTRRepository.java` | OCPP 메시지 UUID 기반 중복 시작 조회 |
| `src/main/java/com/bnlsoft/ocpp/rest/ms_database/repository/OperRechgngHistRepository.java` | 메시지 UUID 기반 중복 MeterValues 조회 |
| `src/main/java/com/bnlsoft/ocpp/central/vo/type/DataTransferMeterValuesModel.java` | 충전량·매입 단가를 `BigDecimal`로 변경 |

### 생성할 테스트·운영 파일

| 경로 | 책임 |
|---|---|
| `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/IdTagProtectorTest.java` | 유효·무효 `idTag`, 카드 마스킹 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingCardClassifierTest.java` | 내부/외부 K 카드 분기 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/SensitiveDataSanitizerTest.java` | 요청·응답·예외 로그 마스킹 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolverTest.java` | 5개 경계, 누락, 중복, 정지 카드 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffSessionServiceTest.java` | TTL, 상태 전이, 잠금, 스냅샷 고정 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/req/common/HandlerUtilityConcurrencyTest.java` | 충전기별 유형·인증키 격리 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferServiceTariffTest.java` | DataTransfer 회원/로밍 단가 응답 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/req/StartTranscationRequestHandlerTariffTest.java` | 시작 게이트와 중복 시작 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountCalculatorTest.java` | 정밀 계산과 최종 절사 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferServiceMeterValuesTest.java` | 보고/적용 단가 분리와 중복 MeterValues |
| `src/test/java/com/bnlsoft/ocpp/rest/me_rest_api/service/MeRestApiClientTest.java` | `/auth`, `/status`, `/trade`, 타임아웃 |
| `src/test/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeApiPropertiesTest.java` | HTTPS 정책과 비운영 HTTP 허용 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandlerTariffTest.java` | 완료 금액, 전송 실패, 중복 종료 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/EnvironmentRoamingChargeFlowTest.java` | 인증부터 종료까지 통합 계약 |
| `src/test/resources/application-test.yml` | 테스트용 H2와 로컬 환경부 API 설정 |
| `src/test/resources/fixtures/me/auth-accepted.json` | `/auth` 정상 응답 샘플 |
| `src/test/resources/fixtures/me/auth-stopped.json` | 정지 카드 응답 샘플 |
| `src/test/resources/fixtures/me/auth-malformed.json` | 잘못된 응답 샘플 |
| `docs/db/migrations/2026-07-28-mog-roaming-tariff-schema.sql` | MOG 정방향 스키마 |
| `docs/db/migrations/2026-07-28-mog-roaming-tariff-schema-rollback.sql` | MOG 스키마 롤백 |
| `docs/db/migrations/2026-07-28-ms-roaming-tariff-schema.sql` | MS 정방향 스키마 |
| `docs/db/migrations/2026-07-28-ms-roaming-tariff-schema-rollback.sql` | MS 스키마 롤백 |
| `docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure.sql` | 용량별 환경부 단가 적용 프로시저 |
| `docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure-rollback.sql` | 감사 백업 기준 단가 복원 |
| `scripts/db/verify-roaming-tariff-migrations.ps1` | 스키마·경계·중복·정밀도 검증 |
| `docs/runbooks/me-capacity-based-roaming-tariff-rollout.md` | 배포·검증·장애 대응·롤백 런북 |

## Interface and Data Model Contract

### 핵심 클래스와 메서드 시그니처

```java
public final class IdTagProtector {
    public Optional<String> normalize(String rawIdTag);
    public Optional<UserType> userType(String rawIdTag);
    public Optional<String> cardNumber(String rawIdTag);
    public String mask(String rawIdTag);
}

public final class RoamingCardClassifier {
    public boolean isInternalMembershipCard(
            UserType userType,
            ChargeStation station,
            String tokenId);
    public boolean isExternalEnvironmentCard(
            UserType userType,
            ChargeStation station,
            String tokenId);
}

public final class RoamingTariffResolver {
    public RoamingTariffResolution resolve(
            String cardNumber,
            String stationCode,
            int chargerId,
            int outletId,
            ZonedDateTime requestedAt);
}

public class RoamingTariffSessionService {
    public HCertify recordAuthorization(
            String cardNumber,
            String stationCode,
            int chargerId,
            int outletId,
            int chargerType,
            RoamingTariffResolution resolution,
            ZonedDateTime authorizedAt);
    public Optional<HCertify> bindTransaction(
            String cardNumber,
            String stationCode,
            int chargerId,
            int outletId,
            int transactionId,
            String certKey,
            ZonedDateTime startedAt);
    public Optional<HCertify> findActive(
            String stationCode,
            int chargerId,
            int outletId,
            int transactionId);
    public boolean releaseBinding(
            String stationCode,
            int chargerId,
            int outletId,
            int transactionId);
    public Optional<HCertify> complete(
            String stationCode,
            int chargerId,
            int outletId,
            int transactionId,
            ZonedDateTime completedAt);
}

public final class ChargingAmountCalculator {
    public BigDecimal calculateInterval(
            BigDecimal energyKwh,
            BigDecimal appliedUnitPrice);
    public ChargingAmountSummary summarize(
            List<OperRechgngHist> readings);
    public int floorToWon(BigDecimal amount);
}

public class RoamingChargeCompletionService {
    public RoamingChargeCompletion prepare(
            String stationCode,
            int chargerId,
            int outletId,
            int transactionId,
            String cardNumber,
            ZonedDateTime startedAt,
            ZonedDateTime endedAt,
            ChargingAmountSummary amount);
    public HChargeComplete recordTradeResult(
            int completionId,
            MeTradeResult result,
            ZonedDateTime attemptedAt);
}
```

### 저장소 시그니처

```java
List<TbRoamingDate> findAllMatchingAgreement(
        String businessId,
        int companyId,
        ZonedDateTime requestedAt);

List<TbRoamingPrice> findAllMatchingPrice(
        String businessId,
        int companyId,
        int roamingIdx,
        int chargerCapacity);

Optional<HCertify> findFirstAuthorizedForUpdate(
        String stationCode,
        int chargerId,
        int outletId,
        String cardNumber,
        RoamingTariffStatus status,
        ZonedDateTime validAfter);

Optional<HCertify> findByStationCodeAndChargerIdAndOutletIdAndTransactionId(
        String stationCode,
        int chargerId,
        int outletId,
        int transactionId);

Optional<StarttrTR> findFirstByKey_UuidOrderByKey_TranStartDttmDesc(
        String uuid);

Optional<OperRechgngHist> findFirstByUuid(String uuid);

Optional<HChargeComplete> findFirstByStationCodeAndChargerIdAndOutletIdAndTransactionId(
        String stationCode,
        int chargerId,
        int outletId,
        int transactionId);
```

### 외부 API 시그니처

```java
public class MeRestApiClient {
    public MeAuthResult sendAuth(String cardNumber);
    public ResponseEntity<String> sendStatus(MeChargerStatusDto dto);
    public MeTradeResult sendTrade(MeChargerHistoryDto dto);
}
```

- `/auth`, `/status`, `/trade`의 URL 경로와 JSON 필드명은 유지한다.
- `MeRestApiClient`는 응답을 인스턴스 필드에 저장하지 않는다.
- `/trade.pow`는 `ChargingAmountSummary.energyKwh × 1000`의 정수 Wh, `/trade.mon`은 `finalWon`을 사용한다.
- `/trade` 성공/실패와 응답 본문은 `h_charge_complete`에 저장하되 카드 원문은 저장하지 않는다.

### 상태 전이

```text
DataTransfer Authorize 성공: AUTHORIZED
StartTransaction 성공:      AUTHORIZED -> ACTIVE
StopTransaction 저장 완료:  ACTIVE -> COMPLETED
시작 저장 보상 또는 만료:    AUTHORIZED/ACTIVE -> CANCELLED
```

- `AUTHORIZED`는 기본 300초 TTL을 갖는다.
- 동일 `stationCode + chargerId + outletId + transactionId`는 한 개의 스냅샷과 한 개의 완료 이력만 갖는다.
- 진행 중 DB 기준 단가가 바뀌어도 `ACTIVE` 스냅샷의 `appliedUnitPrice`는 갱신하지 않는다.

## Dependency Graph

| Task | 선행 작업 | 독립 리뷰 산출물 |
|---|---|---|
| Task 1 | 없음 | 테스트 기반, 카드 파싱·분류·로그 마스킹 |
| Task 2 | Task 1 | 커넥터별 런타임 상태 격리 |
| Task 3 | Task 1 | 결정적 단가 resolver |
| Task 4 | Task 3 | MOG 승인 스냅샷 스키마와 상태 서비스 |
| Task 5 | Task 2, Task 3, Task 4 | DataTransfer 단가 승인 통합 |
| Task 6 | Task 2, Task 4 | StartTransaction 게이트와 멱등성 |
| Task 7 | Task 4, Task 6 | MeterValues 정밀 계산과 MS 스키마 |
| Task 8 | Task 1 | 상태 없는 환경부 API 클라이언트 |
| Task 9 | Task 2, Task 4, Task 6, Task 7, Task 8 | StopTransaction 완료·전송 멱등성 |
| Task 10 | Task 3, Task 4, Task 7, Task 9 | 운영 단가 데이터 적용·복원 스크립트 |
| Task 11 | Task 5, Task 6, Task 7, Task 8, Task 9, Task 10 | 전체 회귀 검증과 런북 |

---

## Task 1: 테스트 기반과 카드·로그 보안 경계 구축

**Requirements:** REQ-001, REQ-002, REQ-030, REQ-035, REQ-054, REQ-057, REQ-058

**Files:**

- Modify: `build.gradle`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/IdTagProtector.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingCardClassifier.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/SensitiveDataSanitizer.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/sdk/OcppReqHandlerRegistry.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/sdk/OcppResultHandlerRegistry.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/IdTagProtectorTest.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingCardClassifierTest.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/SensitiveDataSanitizerTest.java`
- Create: `src/test/resources/application-test.yml`

**Interfaces:**

- Consumes: raw OCPP/DataTransfer `idTag`, `ChargeStation`, 활성 멤버십 `tokenId`, 직렬화된 요청·응답 로그 문자열.
- Produces: 검증된 `UserType`, 접두사를 제거한 카드번호, 마스킹 문자열, 내부/외부 K 카드 분류.

**Target shape:**

```java
public Optional<String> cardNumber(String rawIdTag) {
    return normalize(rawIdTag)
            .filter(value -> value.length() <= 64)
            .map(value -> value.substring(1))
            .filter(value -> !value.isBlank());
}

public String mask(String rawIdTag) {
    return cardNumber(rawIdTag)
            .map(value -> value.length() <= 4
                    ? "****"
                    : "****" + value.substring(value.length() - 4))
            .orElse("INVALID");
}
```

`SensitiveDataSanitizer`는 `idTag`, `cardno`, `cardNumber`, `certNum`, `no`, `returnCertKey`, `certifyKey` 키를 대소문자와 snake/camel case 차이에 관계없이 탐지하고 값 전체를 마스킹한다.

- [ ] **Step 1: 실패하는 카드 파싱·분류·로그 테스트 작성**

  테스트 데이터는 가상의 `K1234567890123456`을 사용한다. null, 공백, 한 글자, 알 수 없는 접두사, 64자 초과, 활성 내부 K, 외부 K, 민감 키가 중첩된 JSON을 포함한다.

- [ ] **Step 2: 테스트가 실패하는지 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.IdTagProtectorTest' --tests 'com.bnlsoft.ocpp.rest.service.roaming.RoamingCardClassifierTest' --tests 'com.bnlsoft.ocpp.rest.service.roaming.SensitiveDataSanitizerTest' --no-daemon --console=plain
  ```

  Expected: 신규 클래스가 없어 `compileTestJava`가 실패한다.

- [ ] **Step 3: 테스트 의존성과 최소 구현 추가**

  `build.gradle`에 다음을 추가한다.

  ```groovy
  testImplementation 'org.springframework.boot:spring-boot-starter-test'
  ```

  `IdTagProtector`와 `RoamingCardClassifier`는 무상태 Spring 컴포넌트로 만들고, `SensitiveDataSanitizer`는 Gson 트리를 순회한 복사본만 직렬화한다.

- [ ] **Step 4: OCPP 요청·결과 로그에 sanitizer 적용**

  두 registry의 `ServerConfig.packPretty(info)` 출력 직전에 `SensitiveDataSanitizer.sanitize(String)`를 호출한다. 프로토콜 전송 객체 자체는 수정하지 않는다.

- [ ] **Step 5: 테스트 통과 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.*Test' --no-daemon --console=plain
  ```

  Expected: 카드번호 마지막 4자리만 남고, 내부 멤버십 K 카드와 외부 K 카드 분기 테스트가 모두 통과한다.

- [ ] **Step 6: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  git diff -- build.gradle src/main/java/com/bnlsoft/ocpp/rest/service/roaming src/main/java/com/bnlsoft/ocpp/rest/service/sdk src/test
  git add -- build.gradle src/main/java/com/bnlsoft/ocpp/rest/service/roaming/IdTagProtector.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingCardClassifier.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/SensitiveDataSanitizer.java src/main/java/com/bnlsoft/ocpp/rest/service/sdk/OcppReqHandlerRegistry.java src/main/java/com/bnlsoft/ocpp/rest/service/sdk/OcppResultHandlerRegistry.java src/test/java/com/bnlsoft/ocpp/rest/service/roaming/IdTagProtectorTest.java src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingCardClassifierTest.java src/test/java/com/bnlsoft/ocpp/rest/service/roaming/SensitiveDataSanitizerTest.java src/test/resources/application-test.yml
  git commit -m "test: establish secure roaming tariff test harness"
  ```

  Commit unit: 테스트 도구와 입력·로그 보안 경계만 포함한다.

## Task 2: 커넥터별 충전기 유형과 인증키 상태 격리

**Requirements:** REQ-026, REQ-028, REQ-035

**Files:**

- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/common/HandlerUtility.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/StartTranscationRequestHandler.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/StatusNotificationRequestHandler.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandler.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferService.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/req/common/HandlerUtilityConcurrencyTest.java`

**Interfaces:**

- Consumes: `stationCode`, 정수 `chargerId`, 정수 `outletId`, 인증키.
- Produces: 요청 위치에 해당하는 충전기 유형과 커넥터별 인증키.

**Target signature:**

```java
public int getChargeType(String stationCode, int chargerId, int outletId);
public Optional<String> getCertKey(String stationCode, int chargerId, int outletId);
public void putCertKey(String stationCode, int chargerId, int outletId, String certKey);
public void removeCertKey(String stationCode, int chargerId, int outletId);
```

내부 캐시는 `ConcurrentHashMap<ConnectorKey, String>`을 사용하고, `ConnectorKey`는 세 필드의 값 동등성과 해시를 구현한 불변 클래스다. 충전기 유형은 캐시에 저장하지 않고 `ChargerRepository.findByChargerIdAndStationCodeAndOutletId(int, String, int)`의 현재 행에서 읽으며, 없으면 기존 호환 기본값 `19`를 반환한다.

- [ ] **Step 1: 동시성 실패 테스트 작성**

  100개 병렬 작업이 두 충전소·두 충전기·두 커넥터의 서로 다른 인증키를 반복 저장·조회하도록 만들고, 다른 키가 반환되지 않음을 검증한다. 충전기 유형 조회도 각 repository mock 결과와 일치해야 한다.

- [ ] **Step 2: 현재 구현에서 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.req.common.HandlerUtilityConcurrencyTest' --no-daemon --console=plain
  ```

  Expected: 새 API가 없어 컴파일이 실패하거나, 기존 공유 `chargetType`과 `HashMap` 때문에 격리 단언이 실패한다.

- [ ] **Step 3: HandlerUtility 최소 리팩터링**

  `chargetType`, `chargerId`, `stationCode` 인스턴스 필드를 제거한다. `getCertKeyDictionary()`를 제거하고 네 개의 명시적 메서드만 노출한다.

- [ ] **Step 4: 모든 호출부를 새 API로 이동**

  문자열 연결로 만든 `uniqDicKey`를 제거한다. 각 핸들러는 이미 검증한 station/charger/outlet 값을 넘기고, 로그에는 인증키 원문을 넣지 않는다.

- [ ] **Step 5: 대상 테스트와 컴파일 통과 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.req.common.HandlerUtilityConcurrencyTest' --no-daemon --console=plain
  .\gradlew.bat compileJava --no-daemon --console=plain
  ```

  Expected: 병렬 격리 테스트와 전체 main 소스 컴파일이 통과한다.

- [ ] **Step 6: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  rg -n "getCertKeyDictionary|getChargetType|setChargeType" src/main/java
  git add -- src/main/java/com/bnlsoft/ocpp/rest/service/req/common/HandlerUtility.java src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java src/main/java/com/bnlsoft/ocpp/rest/service/req/StartTranscationRequestHandler.java src/main/java/com/bnlsoft/ocpp/rest/service/req/StatusNotificationRequestHandler.java src/main/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandler.java src/main/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferService.java src/test/java/com/bnlsoft/ocpp/rest/service/req/common/HandlerUtilityConcurrencyTest.java
  git commit -m "refactor: isolate connector runtime state"
  ```

  Expected grep result: 제거 대상 기존 메서드 호출이 0건이다.

## Task 3: 용량별 환경부 단가를 결정적으로 선택

**Requirements:** REQ-003, REQ-004, REQ-005, REQ-006, REQ-007, REQ-008, REQ-009, REQ-010, REQ-011, REQ-022, REQ-023, REQ-024, REQ-027, REQ-028, REQ-031, REQ-032, REQ-033, REQ-034, REQ-041, REQ-042, REQ-043

**Files:**

- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffFailureReason.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolution.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolver.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/TbRoamingPrice.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/TbRoamingDateRepository.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/TbRoamingPriceRepository.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolverTest.java`

**Interfaces:**

- Consumes: 카드번호, station/charger/outlet, 승인 시각, `tb_user_auth`, `charge_station`, `charger`, `tb_member_roaming_date`, `tb_member_roaming_price`.
- Produces: 승인 여부, 실패 사유, 사업자·회사·로밍·가격 행 식별자, 용량 구간, `BigDecimal` 단가, 기준정보 버전.

**Target model:**

```java
@Value
@Builder
public class RoamingTariffResolution {
    boolean accepted;
    RoamingTariffFailureReason failureReason;
    String businessId;
    String businessName;
    Integer companyId;
    Integer roamingIdx;
    Integer priceSubIdx;
    Integer capacityKw;
    Integer startWatt;
    Integer endWatt;
    BigDecimal unitPrice;
    String tariffVersion;
}
```

`RoamingTariffFailureReason` 값은 다음으로 고정한다.

```java
CARD_NOT_FOUND,
CARD_STOPPED,
STATION_NOT_FOUND,
CHARGER_NOT_FOUND,
INVALID_CAPACITY,
AGREEMENT_NOT_FOUND,
AMBIGUOUS_AGREEMENT,
PRICE_NOT_FOUND,
AMBIGUOUS_PRICE,
INVALID_BUSINESS_NAME
```

repository native query는 `LIMIT 1`을 제거하고 정렬된 `List`를 반환한다.

```java
@Query(value =
        "SELECT * FROM tb_member_roaming_price p " +
        "WHERE p.business_id = :businessId " +
        "AND p.company_id = :companyId " +
        "AND p.roaming_idx = :roamingIdx " +
        "AND :chargerCapacity BETWEEN p.start_watt AND p.end_watt " +
        "ORDER BY p.price_sub_idx",
        nativeQuery = true)
List<TbRoamingPrice> findAllMatchingPrice(
        @Param("businessId") String businessId,
        @Param("companyId") int companyId,
        @Param("roamingIdx") int roamingIdx,
        @Param("chargerCapacity") int chargerCapacity);
```

- [ ] **Step 1: 경계와 실패 흐름 테스트 작성**

  최소 케이스:

  - `1`, `29` → `295.0`
  - `30`, `49` → `307.2`
  - `50`, `99` → `325.6`
  - `100`, `199` → `348.4`
  - `200`, 운영 상한 → `393.1`
  - `0`, null 용량 → `INVALID_CAPACITY`
  - 정지·미등록 카드
  - 협약 0건과 2건
  - 가격 0건과 2건
  - 빈 사업자명
  - `307.2`가 `BigDecimal("307.2")`로 보존되는지

- [ ] **Step 2: 테스트 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.RoamingTariffResolverTest' --no-daemon --console=plain
  ```

  Expected: resolver와 목록 조회 API가 없어 컴파일이 실패한다.

- [ ] **Step 3: 가격 엔티티와 목록 조회 구현**

  `TbRoamingPrice`의 네 가격 필드를 `BigDecimal`로 바꾸고 DB 매핑 scale은 기존 `DECIMAL` 정의를 보존한다. 날짜 쿼리도 `ORDER BY roaming_idx` 목록으로 바꾼다.

- [ ] **Step 4: fail-closed resolver 구현**

  각 조회 결과의 크기가 정확히 1인지 확인한 뒤 다음 단계로 이동한다. `tariffVersion`은 `businessId:companyId:roamingIdx:priceSubIdx:updatedAt` 형식으로 만든다. 실패 시 다른 구간이나 이전 요청 값을 사용하지 않는다.

- [ ] **Step 5: 테스트와 비결정 쿼리 제거 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.RoamingTariffResolverTest' --no-daemon --console=plain
  rg -n "LIMIT 1|findFirstByBusinessIdAndCompanyIdAndRomaingIdxAndWatt|findFirstByBusinessIdAndCompanyIdAndDate" src/main/java/com/bnlsoft/ocpp/rest/mog_database
  ```

  Expected: resolver 테스트가 통과하고 grep 결과가 0건이다.

- [ ] **Step 6: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  git add -- src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffFailureReason.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolution.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolver.java src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/TbRoamingPrice.java src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/TbRoamingDateRepository.java src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/TbRoamingPriceRepository.java src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffResolverTest.java
  git commit -m "feat: resolve deterministic capacity roaming tariffs"
  ```

## Task 4: 승인 단가 스냅샷과 상태 전이를 MOG에 저장

**Requirements:** REQ-012, REQ-013, REQ-019, REQ-021, REQ-026, REQ-027, REQ-029, REQ-037, REQ-044, REQ-047

**Files:**

- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffStatus.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffProperties.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffSessionService.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/HCertify.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/HCertifyRepository.java`
- Modify: `src/main/resources/application.yml`
- Create: `docs/db/migrations/2026-07-28-mog-roaming-tariff-schema.sql`
- Create: `docs/db/migrations/2026-07-28-mog-roaming-tariff-schema-rollback.sql`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffSessionServiceTest.java`

**Interfaces:**

- Consumes: `RoamingTariffResolution`, 카드·충전기 위치, 승인/시작/완료 시각, transaction ID, cert key.
- Produces: `h_certify`의 불변 가격 정보와 상태 전이.

**Properties signature:**

```java
@Data
@Component
@ConfigurationProperties(prefix = "roaming.tariff")
public class RoamingTariffProperties {
    private Duration authorizationTtl = Duration.ofMinutes(5);
}
```

**Entity additions:**

```java
@Column(name = "business_id", length = 32)
private String businessId;

@Column(name = "company_id")
private Integer companyId;

@Column(name = "roaming_idx")
private Integer roamingIdx;

@Column(name = "price_sub_idx")
private Integer priceSubIdx;

@Column(name = "charger_capacity")
private Integer chargerCapacity;

@Column(name = "tariff_start_watt")
private Integer tariffStartWatt;

@Column(name = "tariff_end_watt")
private Integer tariffEndWatt;

@Column(name = "applied_unit_price", precision = 12, scale = 3)
private BigDecimal appliedUnitPrice;

@Enumerated(EnumType.STRING)
@Column(name = "tariff_status", length = 16)
private RoamingTariffStatus tariffStatus;

@Column(name = "tariff_version", length = 160)
private String tariffVersion;

@Column(name = "tariff_authorized_at")
private ZonedDateTime tariffAuthorizedAt;

@Column(name = "tariff_started_at")
private ZonedDateTime tariffStartedAt;

@Column(name = "tariff_completed_at")
private ZonedDateTime tariffCompletedAt;

@Column(name = "transaction_id")
private Integer transactionId;

@Column(name = "tariff_failure_reason", length = 40)
private String tariffFailureReason;

@Version
@Column(name = "row_version", nullable = false)
private Long rowVersion;
```

MOG 정방향 SQL은 위 컬럼, `h_certify(stationcode, chargerid, outletid, certnum, tariff_status, tariff_authorized_at)` 조회 인덱스, `h_certify(stationcode, chargerid, outletid, transaction_id)` 유니크 인덱스, `roaming_tariff_change_audit` append-only 감사 테이블을 생성한다.

- [ ] **Step 1: 상태·TTL·동시 바인딩 테스트 작성**

  다음을 검증한다.

  - 승인 성공/실패 모두 원인과 기준 식별자가 기록된다.
  - 300초 이내 동일 카드·커넥터 승인만 시작에 바인딩된다.
  - 만료되거나 실패한 승인으로는 시작하지 않는다.
  - 두 스레드가 같은 승인을 바인딩하면 한 건만 `ACTIVE`가 된다.
  - 바인딩 후 기준 단가 repository 값이 바뀌어도 snapshot 단가는 변하지 않는다.
  - `releaseBinding`은 아직 완료되지 않은 동일 거래만 `CANCELLED`로 바꾼다.

- [ ] **Step 2: 테스트 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.RoamingTariffSessionServiceTest' --no-daemon --console=plain
  ```

  Expected: 상태 엔티티와 서비스가 없어 컴파일이 실패한다.

- [ ] **Step 3: repository 잠금 쿼리와 상태 서비스 구현**

  승인 바인딩 조회에는 `@Lock(LockModeType.PESSIMISTIC_WRITE)`와 `@Transactional("mogTransactionManager")`를 사용한다. `recordAuthorization`은 resolver 결과가 실패여도 `certResult=0`과 `tariffFailureReason`을 기록한다.

- [ ] **Step 4: 설정 추가**

  `application.yml`에 단가 값 없이 TTL만 추가한다.

  ```yaml
  roaming:
    tariff:
      authorization-ttl: ${ROAMING_TARIFF_AUTHORIZATION_TTL:PT5M}
  ```

- [ ] **Step 5: MOG 정방향·롤백 SQL 작성**

  롤백 SQL은 새 인덱스와 새 컬럼을 명시적으로 제거한다. 감사 테이블은 운영 감사 보존을 위해 기본 롤백에서 삭제하지 않고 `RENAME TABLE roaming_tariff_change_audit TO roaming_tariff_change_audit_rollback_20260728`로 보존한다.

- [ ] **Step 6: 테스트와 SQL 정적 검증**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.RoamingTariffSessionServiceTest' --no-daemon --console=plain
  rg -n "applied_unit_price|tariff_status|transaction_id|row_version|roaming_tariff_change_audit" docs/db/migrations/2026-07-28-mog-roaming-tariff-schema.sql
  ```

  Expected: 상태 테스트가 통과하고 SQL에서 다섯 핵심 항목이 확인된다.

- [ ] **Step 7: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  git add -- src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffStatus.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffProperties.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffSessionService.java src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/HCertify.java src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/HCertifyRepository.java src/main/resources/application.yml docs/db/migrations/2026-07-28-mog-roaming-tariff-schema.sql docs/db/migrations/2026-07-28-mog-roaming-tariff-schema-rollback.sql src/test/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTariffSessionServiceTest.java
  git commit -m "feat: persist roaming tariff authorization snapshots"
  ```

## Task 5: DataTransfer Authorize에 resolver와 snapshot 연결

**Requirements:** REQ-001, REQ-002, REQ-003, REQ-004, REQ-005, REQ-006, REQ-009, REQ-010, REQ-011, REQ-012, REQ-025, REQ-027, REQ-029, REQ-031, REQ-032, REQ-033, REQ-034, REQ-035, REQ-048, REQ-049

**Files:**

- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferService.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferServiceTariffTest.java`

**Interfaces:**

- Consumes: DataTransfer `Authorize`의 `idTag`, `connectorId`와 연결된 charger master.
- Produces: 기존 필드 `corporationName`, `roamingPrice`, `enableRoaming`, `cardStatus` 및 `h_certify` 승인 기록.

**Target flow:**

```java
Optional<String> cardNumber = idTagProtector.cardNumber(payload.getIdTag());
Optional<UserType> userType = idTagProtector.userType(payload.getIdTag());

if (cardNumber.isEmpty() || userType.isEmpty()) {
    rejectDataTransfer(info, RoamingTariffFailureReason.CARD_NOT_FOUND);
    return;
}

if (roamingCardClassifier.isInternalMembershipCard(
        userType.get(), chargeStation, tokenId)) {
    authorizeWithExistingMembershipPrice(info, payload, charger, userAuth);
    return;
}

RoamingTariffResolution resolution = roamingTariffResolver.resolve(
        cardNumber.get(),
        stationCode,
        chargerId,
        payload.getConnectorId(),
        ServerConfig.now());

roamingTariffSessionService.recordAuthorization(
        cardNumber.get(),
        stationCode,
        chargerId,
        payload.getConnectorId(),
        handlerUtility.getChargeType(
                stationCode, chargerId, payload.getConnectorId()),
        resolution,
        ServerConfig.now());
```

성공 응답의 `roamingPrice`는 `BigDecimal`을 그대로 JSON 숫자로 직렬화한다. `businessName`이 비어 있거나 resolver가 실패하면 `Rejected`와 `{}`를 반환한다.

- [ ] **Step 1: 핸들러 계약 테스트 작성**

  케이스:

  - 외부 K 카드 정상 → `Accepted`, `enableRoaming="1"`, `roamingPrice=307.2`, snapshot 1건.
  - 내부 멤버십 K → 기존 `unit_price_detail` 값, resolver 호출 0회.
  - 정지 카드, 용량 없음, 협약 없음, 단가 없음, 중복 단가 → `Rejected`, 기본 단가 없음.
  - 잘못된 `idTag`와 connector → 처리되지 않은 예외 없음.
  - 기존 네 응답 필드명 유지.

- [ ] **Step 2: 현재 코드에서 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.impl.DefaultChargerInitiatedDataTransferServiceTariffTest' --no-daemon --console=plain
  ```

  Expected: resolver/session 의존성 미사용과 snapshot 미저장 단언으로 실패한다.

- [ ] **Step 3: 직접 repository 단가 선택을 resolver 호출로 교체**

  `authorize(ReqHandleInfo<DataTransferRequest>)`에서 `TbRoamingDateRepository`와 `TbRoamingPriceRepository` 직접 조회를 제거한다. 회원 단가 분기는 변경하지 않는다.

- [ ] **Step 4: 승인 결과 저장과 마스킹 로그 적용**

  성공과 실패 모두 `RoamingTariffSessionService.recordAuthorization`으로 추적하고, 운영 로그에는 failure reason, station/charger/outlet, capacity, tariff version만 넣는다. 카드 원문과 전체 `idTag`는 넣지 않는다.

- [ ] **Step 5: 테스트와 응답 호환성 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.impl.DefaultChargerInitiatedDataTransferServiceTariffTest' --no-daemon --console=plain
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.*Test' --no-daemon --console=plain
  ```

  Expected: 회원 단가 회귀, 외부 단가 승인, 모든 실패 안전 테스트가 통과한다.

- [ ] **Step 6: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  git diff -- src/main/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferService.java src/test/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferServiceTariffTest.java
  git add -- src/main/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferService.java src/test/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferServiceTariffTest.java
  git commit -m "feat: apply roaming tariff during data transfer authorization"
  ```

## Task 6: K 카드 StartTransaction 게이트와 멱등성 적용

**Requirements:** REQ-013, REQ-020, REQ-026, REQ-035, REQ-037, REQ-050

**Files:**

- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/StartTranscationRequestHandler.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/ms_database/repository/StarttrTRRepository.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/StarttrTR.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/req/StartTranscationRequestHandlerTariffTest.java`

**Interfaces:**

- Consumes: OCPP `StartTransactionRequest`, 메시지 UUID, 유효 `AUTHORIZED` snapshot.
- Produces: 기존 `StartTransactionConfirmation`, 하나의 MS 시작 이력, `ACTIVE` snapshot, 커넥터 인증키.

**Target sequence:**

1. `info.getMsgId()`로 기존 `StarttrTR`을 조회한다.
2. 기존 행이 있으면 새 transaction ID, 인증키, snapshot을 만들지 않고 같은 transaction ID와 `Accepted`를 반환한다.
3. 신규 K 카드이면 유효한 `AUTHORIZED` snapshot을 조회한다.
4. transaction ID와 인증키를 생성하고 MOG snapshot을 `ACTIVE`로 바인딩한다.
5. MS 시작 이력을 저장한다.
6. MS 저장이 실패하면 `RoamingTariffSessionService.releaseBinding`으로 해당 snapshot을 `CANCELLED` 처리하고 OCPP 오류를 반환한다.
7. snapshot이 없거나 만료되면 transaction ID `0`, `AuthorizationStatus.Invalid`를 반환하고 MS 시작 이력을 만들지 않는다.

**Repository addition:**

```java
Optional<StarttrTR> findFirstByKey_UuidOrderByKey_TranStartDttmDesc(
        String uuid);
```

`StarttrTR.Key.uuid`에는 새 시작 요청의 `info.getMsgId()`가 저장되어야 한다.

- [ ] **Step 1: 시작 게이트와 중복 요청 테스트 작성**

  케이스:

  - 유효 외부 K snapshot → `Accepted`, snapshot `ACTIVE`, 동일 transaction ID.
  - snapshot 없음/만료/실패 상태 → `Invalid`, 시작 이력 0건.
  - 같은 message UUID 재수신 → transaction ID와 결과 재사용, ID manager 호출 1회.
  - 서로 다른 커넥터의 동시 시작 → 각 snapshot과 인증키가 섞이지 않음.
  - MS 저장 예외 → snapshot `CANCELLED`, 인증키 캐시 미등록.
  - K 이외 기존 카드 유형 → 기존 분기 회귀.

- [ ] **Step 2: 테스트 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.req.StartTranscationRequestHandlerTariffTest' --no-daemon --console=plain
  ```

  Expected: 현재 K 분기가 최신 `h_certify`를 무조건 사용하고 중복 UUID를 조회하지 않아 실패한다.

- [ ] **Step 3: 중복 요청 조기 반환 구현**

  transaction ID 생성보다 먼저 UUID 조회를 수행한다. 기존 `StarttrTR`에서 `tranId`를 읽어 기존 OCPP 응답 형식으로 반환한다.

- [ ] **Step 4: K 카드 snapshot 바인딩과 보상 구현**

  `getCertCont(String)` 직접 substring 대신 `IdTagProtector`를 사용한다. snapshot 검증이 끝난 뒤에만 transaction ID와 인증키를 만들고, 저장 순서와 보상 호출을 target sequence대로 고정한다.

- [ ] **Step 5: 테스트와 프로토콜 회귀 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.req.StartTranscationRequestHandlerTariffTest' --no-daemon --console=plain
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.RoamingTariffSessionServiceTest' --no-daemon --console=plain
  ```

  Expected: 정상 시작, 거부, 중복, 보상, 동시성 케이스가 모두 통과한다.

- [ ] **Step 6: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  git add -- src/main/java/com/bnlsoft/ocpp/rest/service/req/StartTranscationRequestHandler.java src/main/java/com/bnlsoft/ocpp/rest/ms_database/repository/StarttrTRRepository.java src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/StarttrTR.java src/test/java/com/bnlsoft/ocpp/rest/service/req/StartTranscationRequestHandlerTariffTest.java
  git commit -m "feat: gate roaming start transactions"
  ```

## Task 7: MeterValues에 서버 적용 단가와 정밀 금액 저장

**Requirements:** REQ-014, REQ-015, REQ-016, REQ-017, REQ-018, REQ-020, REQ-024, REQ-029, REQ-036, REQ-045

**Files:**

- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountSummary.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountCalculator.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/central/vo/type/DataTransferMeterValuesModel.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/OperRechgngHist.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/OperRechgHist.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/ms_database/repository/OperRechgngHistRepository.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferService.java`
- Create: `docs/db/migrations/2026-07-28-ms-roaming-tariff-schema.sql`
- Create: `docs/db/migrations/2026-07-28-ms-roaming-tariff-schema-rollback.sql`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountCalculatorTest.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferServiceMeterValuesTest.java`

**Interfaces:**

- Consumes: DataTransfer MeterValues의 구간 충전량 `accTickWh`, 충전기 보고 `slprcUpc`, 활성 snapshot의 `appliedUnitPrice`.
- Produces: 보고 단가, 서버 적용 단가, 구간 미절사 금액, 누적 최종 금액.

**Data type changes:**

```java
// DataTransferMeterValuesModel
private BigDecimal accWh;
private BigDecimal accTickWh;
private BigDecimal slprcUpc;
private BigDecimal crtrUpc;

// OperRechgngHist
@Column(name = "SLPRC_UPC", precision = 12, scale = 3)
private BigDecimal slprcUpc;

@Column(name = "APPLIED_SLPRC_UPC", precision = 12, scale = 3)
private BigDecimal appliedSlprcUpc;

@Column(name = "RECHG_WH", precision = 16, scale = 6)
private BigDecimal rechgWh;

@Column(name = "RECHG_AMT", precision = 18, scale = 6)
private BigDecimal rechgAmt;
```

`OperRechgHist.rechgWh`, `rechgAmt`, `prchsAmt`, `totWh`도 동일한 원칙으로 `BigDecimal`로 바꾸고, `APPLIED_UNIT_PRICE DECIMAL(12,3)`을 추가한다.

**Calculator contract:**

```java
public BigDecimal calculateInterval(
        BigDecimal energyKwh,
        BigDecimal appliedUnitPrice) {
    requireNonNegative(energyKwh, "energyKwh");
    requirePositive(appliedUnitPrice, "appliedUnitPrice");
    return energyKwh.multiply(appliedUnitPrice);
}

public int floorToWon(BigDecimal amount) {
    requireNonNegative(amount, "amount");
    return amount.setScale(0, RoundingMode.FLOOR).intValueExact();
}
```

구간별 금액에는 원 단위 반올림을 적용하지 않는다. `summarize(List<OperRechgngHist>)`가 저장된 `rechgAmt`를 합산한 후 한 번만 절사한다.

- [ ] **Step 1: 계산과 MeterValues 실패 테스트 작성**

  케이스:

  - `0.123kWh × 307.2원 = 37.7856원`.
  - 여러 구간 `37.7856 + 65.12`를 합한 뒤 `102원`.
  - 충전기 보고 `295.0`, snapshot `307.2`이면 두 값은 모두 저장되고 계산은 `307.2`.
  - 음수 충전량, 0 이하 적용 단가, int 범위 초과 금액은 명시적 예외.
  - 같은 message UUID 재수신은 진행 이력 1건.
  - ACTIVE snapshot이 없는 외부 K 거래의 MeterValues는 `Rejected`이고 이력을 만들지 않음.

- [ ] **Step 2: 테스트 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.ChargingAmountCalculatorTest' --tests 'com.bnlsoft.ocpp.rest.service.impl.DefaultChargerInitiatedDataTransferServiceMeterValuesTest' --no-daemon --console=plain
  ```

  Expected: 계산기와 적용 단가 필드가 없어 컴파일이 실패한다.

- [ ] **Step 3: BigDecimal 모델과 계산기 구현**

  `OperRechgngHist.newInstance` 시그니처를 다음으로 바꾼다.

  ```java
  public static OperRechgngHist newInstance(
          CsmsBoot master,
          DataTransferMeterValuesModel model,
          String userNo,
          BigDecimal appliedUnitPrice,
          String requestUuid,
          ChargingAmountCalculator calculator);
  ```

  `slprcUpc`에는 충전기 보고값, `appliedSlprcUpc`에는 snapshot 단가, `rechgAmt`에는 계산 결과를 저장한다.

- [ ] **Step 4: MeterValues 활성 snapshot과 멱등 조회 연결**

  저장 전에 `OperRechgngHistRepository.findFirstByUuid(info.getMsgId())`를 조회한다. 기존 행이면 새로 저장하지 않고 기존 누적 금액으로 성공 응답을 만든다. 외부 K이면 `RoamingTariffSessionService.findActive`에서 단가를 가져온다.

- [ ] **Step 5: MS 스키마 정방향·롤백 SQL 작성**

  정방향 SQL:

  - 기존 `SLPRC_UPC`, `PRCHS_UPC`, `ACC_WH`, `RECHG_WH`를 적절한 `DECIMAL`로 정규화.
  - `oper_rechgng_hist.APPLIED_SLPRC_UPC`, `RECHG_AMT` 추가.
  - `oper_rechg_hist.APPLIED_UNIT_PRICE` 추가 및 금액·충전량 `DECIMAL` 정규화.
  - `oper_rechgng_hist.UUID` 인덱스 추가.

  롤백 SQL은 신규 컬럼과 인덱스만 제거한다. 기존 컬럼을 부동소수점으로 되돌리는 축소 변환은 데이터 손실 위험 때문에 자동 롤백하지 않고 런북의 수동 승인 단계로 남긴다.

- [ ] **Step 6: 대상 테스트와 타입 잔존 검사**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.ChargingAmountCalculatorTest' --tests 'com.bnlsoft.ocpp.rest.service.impl.DefaultChargerInitiatedDataTransferServiceMeterValuesTest' --no-daemon --console=plain
  rg -n "Double (slprcUpc|rechgWh|rechgAmt|prchsAmt|totWh)|double (slprcUpc|rechgWh|rechgAmt)" src/main/java/com/bnlsoft/ocpp/rest/ms_database src/main/java/com/bnlsoft/ocpp/central/vo/type/DataTransferMeterValuesModel.java
  ```

  Expected: 테스트가 통과하고 과금 경로의 제거 대상 부동소수점 선언이 0건이다.

- [ ] **Step 7: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  git add -- src/main/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountSummary.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountCalculator.java src/main/java/com/bnlsoft/ocpp/central/vo/type/DataTransferMeterValuesModel.java src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/OperRechgngHist.java src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/OperRechgHist.java src/main/java/com/bnlsoft/ocpp/rest/ms_database/repository/OperRechgngHistRepository.java src/main/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferService.java docs/db/migrations/2026-07-28-ms-roaming-tariff-schema.sql docs/db/migrations/2026-07-28-ms-roaming-tariff-schema-rollback.sql src/test/java/com/bnlsoft/ocpp/rest/service/roaming/ChargingAmountCalculatorTest.java src/test/java/com/bnlsoft/ocpp/rest/service/impl/DefaultChargerInitiatedDataTransferServiceMeterValuesTest.java
  git commit -m "feat: calculate charging amounts from tariff snapshots"
  ```

## Task 8: 환경부 API 클라이언트를 상태 없이 구성

**Requirements:** REQ-026, REQ-028, REQ-029, REQ-039, REQ-051, REQ-053, REQ-058, REQ-059

**Files:**

- Create: `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeApiProperties.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeRestClientConfig.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/dto/MeAuthResult.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/dto/MeTradeResult.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/service/MeRestApiClient.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java`
- Modify: `src/main/resources/application.yml`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/me_rest_api/service/MeRestApiClientTest.java`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeApiPropertiesTest.java`
- Create: `src/test/resources/fixtures/me/auth-accepted.json`
- Create: `src/test/resources/fixtures/me/auth-stopped.json`
- Create: `src/test/resources/fixtures/me/auth-malformed.json`

**Interfaces:**

- Consumes: 환경부 카드번호, `/auth` JSON, status/trade DTO, 환경변수 기반 URL·타임아웃.
- Produces: 불변 `MeAuthResult`, `MeTradeResult`, 기존 `/status` 응답.

**Target properties:**

```java
@Data
@Validated
@Component
@ConfigurationProperties(prefix = "me.api")
public class MeApiProperties {
    @NotNull
    private URI baseUrl;
    @NotNull
    private Duration connectTimeout = Duration.ofSeconds(3);
    @NotNull
    private Duration readTimeout = Duration.ofSeconds(5);
    private boolean allowInsecureTransport;

    public void validateTransport() {
        boolean https = "https".equalsIgnoreCase(baseUrl.getScheme());
        if (!https && !allowInsecureTransport) {
            throw new IllegalStateException(
                    "ME API requires HTTPS unless insecure transport is explicitly allowed");
        }
    }
}
```

`application.yml`:

```yaml
me:
  api:
    base-url: ${ME_API_BASE_URL}
    connect-timeout: ${ME_API_CONNECT_TIMEOUT:PT3S}
    read-timeout: ${ME_API_READ_TIMEOUT:PT5S}
    allow-insecure-transport: ${ME_API_ALLOW_INSECURE_TRANSPORT:false}
```

`application-test.yml`은 `http://127.0.0.1:18080/me/send`와 `allow-insecure-transport: true`를 사용한다.

- [ ] **Step 1: API 파싱·동시성·통신 정책 테스트 작성**

  케이스:

  - 정상 카드 한 건 → accepted, business ID, 응답 코드.
  - 정지 카드, 0건/2건, malformed JSON, 4xx/5xx, timeout.
  - 두 동시 `/auth` 응답의 business ID가 섞이지 않음.
  - HTTPS 기본 허용, HTTP 기본 거부, 테스트 설정 HTTP 명시 허용.
  - `/status`와 `/trade` 경로와 JSON 필드명 유지.

- [ ] **Step 2: 현재 구현에서 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.me_rest_api.service.MeRestApiClientTest' --tests 'com.bnlsoft.ocpp.rest.me_rest_api.config.MeApiPropertiesTest' --no-daemon --console=plain
  ```

  Expected: 현재 클라이언트의 고정 URL, mutable 결과 필드, 직접 생성 `RestTemplate` 때문에 실패한다.

- [ ] **Step 3: properties와 전용 RestTemplate 구성**

  `RestTemplateBuilder`에 connect/read timeout을 적용하고 `@Qualifier("meRestTemplate")`로 클라이언트에 주입한다. URL은 `baseUrl.resolve("./auth")`, `status`, `trade`로 조합한다.

- [ ] **Step 4: MeRestApiClient를 무상태 결과 반환 방식으로 변경**

  `romingData`, `romingResult`, `certOperatorBy`, getter를 제거한다. raw response는 최대 길이를 제한해 결과에 담고, 로그에 카드번호와 전체 응답 원문을 남기지 않는다.

- [ ] **Step 5: AuthorizeRequestHandler 가변 필드 제거**

  `new MeRestApiClient()` 호출과 `romingData`, `romingReturn`, `certResult`, `businessCode`, `certOperatorBy` 필드를 제거한다. `kmeGlobalAuthorize(AuthorizeRequest, ReqHandleInfo<AuthorizeRequest>)` 안의 지역 `MeAuthResult`만 사용한다.

- [ ] **Step 6: 테스트와 고정 URL 검사**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.me_rest_api.*' --no-daemon --console=plain
  rg -n "new MeRestApiClient|new RestTemplate|222\\.239\\.231\\.72|BASE_URL" src/main/java/com/bnlsoft/ocpp/rest/me_rest_api src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java
  ```

  Expected: API 테스트가 통과하고 제거 대상 고정 생성·주소가 0건이다.

- [ ] **Step 7: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  git add -- src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeApiProperties.java src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeRestClientConfig.java src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/dto/MeAuthResult.java src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/dto/MeTradeResult.java src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/service/MeRestApiClient.java src/main/java/com/bnlsoft/ocpp/rest/service/req/AuthorizeRequestHandler.java src/main/resources/application.yml src/test/java/com/bnlsoft/ocpp/rest/me_rest_api/service/MeRestApiClientTest.java src/test/java/com/bnlsoft/ocpp/rest/me_rest_api/config/MeApiPropertiesTest.java src/test/resources/fixtures/me/auth-accepted.json src/test/resources/fixtures/me/auth-stopped.json src/test/resources/fixtures/me/auth-malformed.json
  git commit -m "refactor: make environment api client stateless and configurable"
  ```

## Task 9: StopTransaction 완료 금액과 환경부 거래를 멱등 처리

**Requirements:** REQ-016, REQ-017, REQ-018, REQ-020, REQ-021, REQ-029, REQ-038, REQ-039, REQ-040, REQ-046, REQ-050, REQ-052

**Files:**

- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTradeStatus.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingChargeCompletion.java`
- Create: `src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingChargeCompletionService.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/HChargeComplete.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/HChargeCompleteRepository.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/OperRechgHist.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandler.java`
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/dto/MeChargerHistoryDto.java`
- Modify: `docs/db/migrations/2026-07-28-mog-roaming-tariff-schema.sql`
- Modify: `docs/db/migrations/2026-07-28-mog-roaming-tariff-schema-rollback.sql`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandlerTariffTest.java`

**Interfaces:**

- Consumes: 시작 거래, ACTIVE snapshot, 같은 transaction의 진행 이력, OCPP 종료 계량값, 환경부 `/trade`.
- Produces: 동일한 최종 충전량·적용 단가·최종 금액을 가진 `oper_rechg_hist`, `h_charge_complete`, `/trade` 요청과 단일 OCPP 종료 응답.

**Completion model changes:**

```java
@Column(name = "charge_discharge_amount", precision = 16, scale = 6)
private BigDecimal chargeDiscargeAmount;

@Column(name = "charge_discharge_fare", precision = 18, scale = 6)
private BigDecimal chargeDischargeFare;

@Column(name = "reduced_charge_fare", precision = 18, scale = 0)
private BigDecimal reducedChargeFare;

@Column(name = "started_at_unit_price", precision = 12, scale = 3)
private BigDecimal startedAtUnitPrice;

@Column(name = "end_at_unit_price", precision = 12, scale = 3)
private BigDecimal endAtUnitPrice;

@Enumerated(EnumType.STRING)
@Column(name = "me_trade_status", length = 16)
private RoamingTradeStatus meTradeStatus;

@Column(name = "me_trade_attempted_at")
private ZonedDateTime meTradeAttemptedAt;
```

`RoamingTradeStatus`는 `NOT_APPLICABLE`, `PENDING`, `SUCCEEDED`, `FAILED`로 고정한다.

**Idempotent completion flow:**

1. 시작 거래가 없으면 기존 OCPP `InternalError`를 반환하고 저장·전송하지 않는다.
2. 완료 이력을 transaction key로 먼저 조회한다.
3. 기존 행이 있으면 상태가 `PENDING`, `SUCCEEDED`, `FAILED` 어느 것이든 새 `/trade`를 호출하지 않고 최초 OCPP 성공 결과를 재사용한다.
4. 신규이면 ACTIVE snapshot과 진행 이력을 읽어 `ChargingAmountSummary`를 만든다.
5. MS `oper_rechg_hist`에 snapshot 단가와 같은 최종 값을 저장한다.
6. MOG 완료 이력을 `PENDING`으로 멱등 생성한다. DB unique 충돌 시 기존 행을 재조회하고 전송하지 않는다.
7. 외부 K 카드일 때만 `/trade`를 한 번 호출한다.
8. 성공은 `SUCCEEDED`, 예외·비정상 응답은 `FAILED`와 제한된 오류 사유로 저장한다.
9. 환경부 결과와 무관하게 OCPP 종료 성공 응답을 만들고 snapshot을 `COMPLETED`로 전이한다.

**Trade values:**

```java
dto.setPow(amount.getEnergyKwh()
        .multiply(new BigDecimal("1000"))
        .setScale(0, RoundingMode.FLOOR)
        .toPlainString());
dto.setMon(Integer.toString(amount.getFinalWon()));
```

`startedAtUnitPrice`와 `endAtUnitPrice`는 같은 snapshot 단가를 저장한다. `/trade.bprice`, `tbprice`, `bmon`은 P-009에 따라 기존 null 동작을 유지한다.

- [ ] **Step 1: 종료와 전송 실패 테스트 작성**

  케이스:

  - 진행 이력 합계와 snapshot 단가로 세 저장소/요청 값이 동일.
  - DB 단가가 도중 변경되어도 완료 단가는 snapshot 값.
  - 종료 요청의 충전기 단가가 달라도 최종 금액은 snapshot 값.
  - 시작 거래 없음 → 오류, 완료 이력 0건.
  - 동일 Stop 재수신 → 완료 이력 1건, `/trade` 1회.
  - 동시에 같은 Stop 두 건 → unique key로 이력 1건, `/trade` 1회.
  - `/trade` 5xx, timeout, malformed body → `FAILED`, OCPP 종료는 성공.
  - 내부 멤버십 K → `NOT_APPLICABLE`, `/trade` 0회.

- [ ] **Step 2: 현재 구현에서 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.req.StopTransactionRequestHandlerTariffTest' --no-daemon --console=plain
  ```

  Expected: 현재 시작·종료 단가가 0이고 중복 완료/전송 방지가 없어 실패한다.

- [ ] **Step 3: 완료 엔티티와 멱등 서비스 구현**

  `RoamingChargeCompletionService`의 두 public 메서드는 `@Transactional("mogTransactionManager")`를 사용한다. 외부 HTTP 호출은 해당 DB 트랜잭션 밖에서 수행한다.

- [ ] **Step 4: StopTransaction을 단일 amount summary로 통합**

  `OperRechgngHist.totalRechgAmt(List<OperRechgngHist>)`의 재계산 호출을 제거한다. 한 번 만든 `ChargingAmountSummary`를 `OperRechgHist`, `HChargeComplete`, `MeChargerHistoryDto`에 전달한다.

- [ ] **Step 5: MOG 스키마 SQL 보강**

  `h_charge_complete` 금액 타입 변경, `me_trade_status`, `me_trade_attempted_at`, transaction key unique index를 Task 4 SQL에 추가한다. 롤백은 새 상태 컬럼과 인덱스를 제거하고 금액 타입 축소는 자동 수행하지 않는다.

- [ ] **Step 6: 테스트와 중복 전송 검사**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.req.StopTransactionRequestHandlerTariffTest' --no-daemon --console=plain
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.ChargingAmountCalculatorTest' --no-daemon --console=plain
  rg -n "setStartedAtUnitPrice\\(0|setEndAtUnitPrice\\(0|totalRechgAmt" src/main/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandler.java
  ```

  Expected: 종료·실패·중복 테스트가 통과하고 제거 대상 0 단가와 재계산 호출이 0건이다.

- [ ] **Step 7: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  git add -- src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingTradeStatus.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingChargeCompletion.java src/main/java/com/bnlsoft/ocpp/rest/service/roaming/RoamingChargeCompletionService.java src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/HChargeComplete.java src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/HChargeCompleteRepository.java src/main/java/com/bnlsoft/ocpp/rest/ms_database/dto/OperRechgHist.java src/main/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandler.java src/main/java/com/bnlsoft/ocpp/rest/me_rest_api/dto/MeChargerHistoryDto.java docs/db/migrations/2026-07-28-mog-roaming-tariff-schema.sql docs/db/migrations/2026-07-28-mog-roaming-tariff-schema-rollback.sql src/test/java/com/bnlsoft/ocpp/rest/service/req/StopTransactionRequestHandlerTariffTest.java
  git commit -m "feat: finalize roaming charges and environment trade status"
  ```

## Task 10: 운영 단가 데이터 적용·감사·복원 절차 작성

**Requirements:** REQ-007, REQ-008, REQ-019, REQ-022, REQ-023, REQ-041, REQ-042, REQ-043, REQ-047, REQ-055, REQ-056, REQ-057

**Files:**

- Create: `docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure.sql`
- Create: `docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure-rollback.sql`
- Create: `scripts/db/verify-roaming-tariff-migrations.ps1`

**Interfaces:**

- Consumes: 승인된 `business_id`, `company_id`, `roaming_idx`, 운영 최대 용량, 변경자, 시행 시각.
- Produces: 정확히 다섯 개의 비중복 용량 구간, 감사 이력, 검증 보고서, batch ID 기반 복원.

**Procedure signature:**

```sql
CREATE PROCEDURE apply_me_capacity_tariff(
    IN p_business_id VARCHAR(32),
    IN p_company_id INT,
    IN p_roaming_idx INT,
    IN p_max_watt INT,
    IN p_changed_by VARCHAR(64),
    IN p_effective_at DATETIME,
    IN p_batch_id CHAR(36)
)
```

프로시저의 transaction 내부 순서:

1. 모든 인자를 null·길이·범위 기준으로 검증한다. `p_max_watt`는 `200` 이상이어야 한다.
2. `tb_member_roaming_date`의 대상 협약이 정확히 한 건이고 시행 시각을 포함하는지 검증한다.
3. 대상 tuple의 가격 행이 정확히 5건인지 검증하고 `price_sub_idx` 오름차순으로 잠근다.
4. 현재 다섯 행을 `roaming_tariff_change_audit`에 `p_batch_id`, old/new 값과 함께 insert한다.
5. 다섯 행을 다음 값으로 갱신한다.

```text
1,   29,          295.0
30,  49,          307.2
50,  99,          325.6
100, 199,         348.4
200, p_max_watt,  393.1
```

6. 경계값 `1,29,30,49,50,99,100,199,200,p_max_watt`가 각각 정확히 한 행과 매칭되는지 재검증한다.
7. 모든 검증이 성공한 경우에만 commit한다. SQL signal 발생 시 전체 rollback한다.

복원 프로시저는 `p_batch_id`에 해당하는 감사 행이 정확히 5건일 때만 old 값을 복원하고, 복원 이벤트도 새 감사 batch로 남긴다.

- [ ] **Step 1: 검증 스크립트의 실패 조건부터 작성**

  PowerShell 스크립트 매개변수:

  ```powershell
  param(
      [Parameter(Mandatory = $true)][string]$MogConnectionName,
      [Parameter(Mandatory = $true)][string]$BusinessId,
      [Parameter(Mandatory = $true)][int]$CompanyId,
      [Parameter(Mandatory = $true)][int]$RoamingIdx,
      [Parameter(Mandatory = $true)][int]$MaximumWatt
  )
  ```

  접속 비밀번호는 명령 인자나 로그에 받지 않고 운영자가 제공한 MySQL option file의 connection name을 사용한다.

- [ ] **Step 2: 프로시저와 rollback SQL 작성**

  행 수, 협약, 범위 중복, 가격 정밀도, audit insert가 하나라도 실패하면 `SIGNAL SQLSTATE '45000'`으로 중단한다. 운영 tuple 값을 스크립트에 하드코딩하지 않는다.

- [ ] **Step 3: 로컬 fixture DB 또는 승인된 복제 DB에서 실패 검증**

  Run:

  ```powershell
  & 'scripts/db/verify-roaming-tariff-migrations.ps1' -MogConnectionName 'mdt-roaming-test' -BusinessId 'ME_TEST' -CompanyId 9999 -RoamingIdx 20260728 -MaximumWatt 500
  ```

  Expected before data procedure: 다섯 구간 또는 가격 불일치가 보고되고 종료 코드가 1이다.

- [ ] **Step 4: 정방향 적용 후 검증**

  Run:

  ```powershell
  Get-Content -LiteralPath 'docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure.sql' -Raw | mysql --login-path=mdt-roaming-test
  mysql --login-path=mdt-roaming-test --execute="CALL apply_me_capacity_tariff('ME_TEST', 9999, 20260728, 500, 'codex-test', '2026-07-28 00:00:00', '11111111-1111-1111-1111-111111111111');"
  & 'scripts/db/verify-roaming-tariff-migrations.ps1' -MogConnectionName 'mdt-roaming-test' -BusinessId 'ME_TEST' -CompanyId 9999 -RoamingIdx 20260728 -MaximumWatt 500
  ```

  Expected: 열 개 경계 probe가 각각 한 행에 매칭되고 가격은 계획의 다섯 값과 일치하며 종료 코드가 0이다.

- [ ] **Step 5: rollback round-trip 검증**

  Run:

  ```powershell
  Get-Content -LiteralPath 'docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure-rollback.sql' -Raw | mysql --login-path=mdt-roaming-test
  mysql --login-path=mdt-roaming-test --execute="CALL rollback_me_capacity_tariff('11111111-1111-1111-1111-111111111111', 'codex-test-rollback', '22222222-2222-2222-2222-222222222222');"
  ```

  Expected: 다섯 행이 감사 테이블의 old 값으로 돌아가고 복원 감사 batch가 5건 추가된다.

- [ ] **Step 6: 리뷰와 커밋**

  Run:

  ```powershell
  git diff --check
  rg -n "295\\.0|307\\.2|325\\.6|348\\.4|393\\.1|SIGNAL SQLSTATE|roaming_tariff_change_audit" docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure.sql
  git add -- docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure.sql docs/db/migrations/2026-07-28-mog-roaming-tariff-data-procedure-rollback.sql scripts/db/verify-roaming-tariff-migrations.ps1
  git commit -m "ops: add roaming tariff database rollout scripts"
  ```

  Expected grep result: 다섯 단가, 실패 중단, 감사 insert가 모두 확인된다.

## Task 11: 전체 흐름 회귀 테스트와 운영 문서 완성

**Requirements:** REQ-018, REQ-020, REQ-025, REQ-029, REQ-030, REQ-036, REQ-039, REQ-040, REQ-048, REQ-049, REQ-050, REQ-051, REQ-052, REQ-053, REQ-054, REQ-055, REQ-056, REQ-058, REQ-059

**Files:**

- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/roaming/EnvironmentRoamingChargeFlowTest.java`
- Create: `docs/runbooks/me-capacity-based-roaming-tariff-rollout.md`
- Modify: `docs/superpowers/specs/me-capacity-based-roaming-tariff-spec.md`
- Modify: `README.md`

**Interfaces:**

- Consumes: 테스트 DB의 카드·충전소·충전기·협약·가격 fixture, 가짜 환경부 API 응답, OCPP/DataTransfer 요청.
- Produces: 승인→시작→계량→종료 전체 흐름의 자동화 증거와 배포/롤백 런북.

**Integration scenarios:**

1. 외부 K 카드, 29kW → 295.0원.
2. 외부 K 카드, 30kW → 307.2원.
3. 외부 K 카드, 50kW → 325.6원.
4. 외부 K 카드, 100kW → 348.4원.
5. 외부 K 카드, 200kW → 393.1원.
6. 내부 멤버십 K 카드 → 기존 회원 단가와 기존 결제 흐름.
7. 승인 후 기준 DB 단가 변경 → 진행·완료 snapshot 단가 유지.
8. 충전기 보고 단가 불일치 → raw 값 보존, snapshot 계산.
9. 중복 Start/Meter/Stop → 각 이력과 `/trade` 한 번.
10. `/trade` 실패 → 완료 이력 `FAILED`, OCPP 종료 성공.
11. 로그 캡처 → 전체 카드번호, `idTag`, 인증키 부재.
12. `/status`와 기존 OCPP/DataTransfer payload 필드 회귀.

- [ ] **Step 1: 전체 흐름 테스트 작성**

  repository 경계를 fake 또는 H2 fixture로 구성하고 환경부 API는 `MockRestServiceServer`로 제어한다. 각 단계가 같은 transaction ID와 tariff version을 공유하는지 단언한다.

- [ ] **Step 2: 통합 테스트 실패 확인**

  Run:

  ```powershell
  .\gradlew.bat test --tests 'com.bnlsoft.ocpp.rest.service.roaming.EnvironmentRoamingChargeFlowTest' --no-daemon --console=plain
  ```

  Expected: 통합 fixture와 최종 연결 단언이 완성되기 전 실패한다.

- [ ] **Step 3: 통합 fixture와 계약 단언 완성**

  테스트에서 운영 카드번호, 실제 사업자 ID, 실제 API URL을 사용하지 않는다. `roamingPrice` JSON 숫자 정밀도, OCPP status, 저장 행 수, `/trade.pow/mon`을 모두 검증한다.

- [ ] **Step 4: 운영 런북 작성**

  런북에 다음을 포함한다.

  - 배포 전 P-001~P-010 승인 기록.
  - MOG/MS 백업 명령을 운영 표준 링크로 연결.
  - MOG schema → MS schema → 단가 procedure → 검증 → 애플리케이션 배포 순서.
  - `ME_API_BASE_URL`, timeout, HTTP 예외 허용 변수 설명.
  - 성공 지표: 단가 승인 실패율, 중복 단가 오류 0건, `/trade` 성공/실패 건수.
  - 실패 건 수동 식별 쿼리와 자동 재시도 금지.
  - 아래 Rollback Plan의 단계와 담당 승인 지점.

- [ ] **Step 5: 명세와 README 연결**

  명세에 이 계획과 구현 커밋 링크 위치를 추가하고, 실제로 승인된 P-001~P-010만 가정에서 확정으로 변경한다. README에는 테스트 명령과 런북 링크를 추가한다.

- [ ] **Step 6: 전체 테스트와 보안 검사**

  Run:

  ```powershell
  .\gradlew.bat clean test --no-daemon --console=plain
  rg -n "222\\.239\\.231\\.72|new MeRestApiClient|LIMIT 1" src/main/java
  rg -n "\"(idTag|cardno|cardNumber|certNum|certifyKey)\"\\s*:\\s*\"K?[0-9A-Za-z]{8,}\"" src/test docs
  git diff --check
  ```

  Expected:

  - `BUILD SUCCESSFUL`.
  - 핵심 회귀와 전체 흐름 테스트가 모두 통과한다.
  - 고정 환경부 주소, 직접 클라이언트 생성, 로밍 쿼리 `LIMIT 1`이 0건이다.
  - 테스트·문서에 평문 민감 식별자가 0건이다.

- [ ] **Step 7: 실행 전 최종 리뷰 요청**

  `superpowers:requesting-code-review`를 사용해 요구사항, 트랜잭션 경계, 멱등성, SQL 롤백, 외부 API 호환성을 검토한다. 리뷰 지적을 반영한 뒤 전체 테스트를 다시 실행한다.

- [ ] **Step 8: 문서와 통합 테스트 커밋**

  Run:

  ```powershell
  git add -- src/test/java/com/bnlsoft/ocpp/rest/service/roaming/EnvironmentRoamingChargeFlowTest.java docs/runbooks/me-capacity-based-roaming-tariff-rollout.md docs/superpowers/specs/me-capacity-based-roaming-tariff-spec.md README.md
  git commit -m "test: verify roaming tariff flow and rollout"
  ```

## API and External Interface Impact

| 인터페이스 | 변경 여부 | 계획된 동작 |
|---|---|---|
| DataTransfer `Authorize` request | 스키마 변경 없음 | 기존 `idTag`, `connectorId` 사용 |
| DataTransfer `Authorize` response | 필드 변경 없음 | `roamingPrice` 값만 DB 용량 구간 단가로 변경 |
| OCPP `Authorize` | 스키마 변경 없음 | 환경부 `/auth` 결과를 지역 객체로 처리 |
| OCPP `StartTransaction` | 스키마 변경 없음 | K 외부 로밍은 유효 snapshot이 있어야 `Accepted` |
| DataTransfer `MeterValues` | 스키마 변경 없음 | 보고 단가 보존, 서버 적용 단가로 계산 |
| OCPP `StopTransaction` | 스키마 변경 없음 | 완료 저장·환경부 전송 멱등 처리 |
| 환경부 `/auth` | 경로·JSON 변경 없음 | 상태 없는 typed result 반환 |
| 환경부 `/status` | 변경 없음 | 회귀 테스트로 기존 동작 보장 |
| 환경부 `/trade` | 경로·JSON 필드 변경 없음 | `pow`, `mon`을 snapshot 기반 최종값으로 전송 |
| 운영 설정 | 신규 | `ME_API_BASE_URL`, connect/read timeout, 비운영 HTTP 허용, snapshot TTL |

## Database Change Summary

### MOG

- `h_certify`: 단가 기준 식별자, 용량 구간, 적용 단가, 상태, transaction ID, 시각, 실패 사유, optimistic version 추가.
- `h_charge_complete`: 금액·단가 `DECIMAL`, 환경부 거래 상태·시각 추가.
- `roaming_tariff_change_audit`: 변경 전후 기준정보, 변경자, 변경시각, 시행시각, batch ID 저장.
- 단가 기준정보: 승인된 tuple별 다섯 비중복 구간으로 갱신.
- 인덱스: 승인 snapshot 조회, transaction snapshot unique, 완료 transaction unique.

### MS

- `oper_rechgng_hist`: 충전기 보고 단가, 서버 적용 단가, 구간 금액을 `DECIMAL`로 저장하고 UUID 인덱스 추가.
- `oper_rechg_hist`: 충전량·금액을 `DECIMAL`로 정규화하고 적용 단가 추가.
- 기존 데이터는 destructive conversion 전에 별도 백업하고, 정방향 스키마는 기존 애플리케이션이 신규 nullable 컬럼을 무시할 수 있게 작성한다.

## Requirement Coverage Matrix

| 요구사항 | 계획 작업 |
|---|---|
| REQ-001, REQ-002 | Task 1, Task 5 |
| REQ-003, REQ-004, REQ-005, REQ-006 | Task 3, Task 5 |
| REQ-007, REQ-008, REQ-009, REQ-010, REQ-011 | Task 3, Task 5, Task 10 |
| REQ-012, REQ-013 | Task 4, Task 5, Task 6 |
| REQ-014, REQ-015 | Task 7 |
| REQ-016, REQ-017, REQ-018 | Task 7, Task 9, Task 11 |
| REQ-019 | Task 4, Task 10 |
| REQ-020, REQ-021 | Task 4, Task 6, Task 7, Task 9, Task 11 |
| REQ-022, REQ-023, REQ-024 | Task 3, Task 7, Task 10 |
| REQ-025, REQ-026, REQ-027, REQ-028 | Task 2, Task 3, Task 5, Task 8, Task 11 |
| REQ-029, REQ-030 | Task 1, Task 4, Task 5, Task 7, Task 8, Task 9, Task 11 |
| REQ-031, REQ-032, REQ-033, REQ-034, REQ-035 | Task 3, Task 5, Task 6 |
| REQ-036, REQ-037, REQ-038, REQ-039, REQ-040 | Task 6, Task 7, Task 8, Task 9, Task 11 |
| REQ-041, REQ-042, REQ-043 | Task 3, Task 10 |
| REQ-044, REQ-045, REQ-046, REQ-047 | Task 4, Task 7, Task 9, Task 10 |
| REQ-048, REQ-049, REQ-050 | Task 5, Task 6, Task 9, Task 11 |
| REQ-051, REQ-052, REQ-053 | Task 8, Task 9, Task 11 |
| REQ-054, REQ-055, REQ-056, REQ-057, REQ-058, REQ-059 | Task 1, Task 3, Task 8, Task 10, Task 11 |

## Acceptance Test Mapping

| 수용 기준 | 테스트 |
|---|---|
| AC-001~AC-006 | `RoamingTariffResolverTest`, DB migration verifier |
| AC-007 | `DefaultChargerInitiatedDataTransferServiceTariffTest` |
| AC-008 | resolver, DataTransfer authorize, StartTransaction 테스트 |
| AC-009 | `RoamingTariffSessionServiceTest`, 전체 흐름 테스트 |
| AC-010 | MeterValues, StopTransaction 테스트 |
| AC-011 | Start, MeterValues, StopTransaction 중복 테스트 |
| AC-012 | `StopTransactionRequestHandlerTariffTest` |
| AC-013 | resolver, calculator, entity persistence 테스트 |
| AC-014 | 환경부 API와 OCPP/DataTransfer 회귀 테스트 |
| AC-015 | 전체 Gradle 테스트 suite |
| AC-016 | sanitizer, 설정 정책, SQL 권한·감사 리뷰 |

## Rollback Plan

### 애플리케이션 롤백

1. 신규 단가 승인 트래픽을 운영 절차에 따라 중지하거나 유지보수 모드로 전환한다.
2. 배포 커밋을 역순으로 `git revert`하여 이전 애플리케이션 이미지를 만든다. `git reset --hard`는 사용하지 않는다.
3. 이전 애플리케이션 이미지를 배포한다.
4. 신규 nullable 컬럼과 감사 테이블은 이전 코드가 무시할 수 있으므로 즉시 제거하지 않는다.
5. 이전 버전의 OCPP/DataTransfer smoke test와 환경부 `/status`를 검증한다.

배포 런북에 기록된 각 커밋을 제목으로 한 건씩 확인하고 역순으로 되돌린다.

```powershell
$rollbackSubjects = @(
    'test: verify roaming tariff flow and rollout',
    'ops: add roaming tariff database rollout scripts',
    'feat: finalize roaming charges and environment trade status',
    'refactor: make environment api client stateless and configurable',
    'feat: calculate charging amounts from tariff snapshots',
    'feat: gate roaming start transactions',
    'feat: apply roaming tariff during data transfer authorization',
    'feat: persist roaming tariff authorization snapshots',
    'feat: resolve deterministic capacity roaming tariffs',
    'refactor: isolate connector runtime state',
    'test: establish secure roaming tariff test harness'
)
foreach ($subject in $rollbackSubjects) {
    $hashes = @(git log --format='%H' --fixed-strings --grep="$subject")
    if ($hashes.Count -ne 1) {
        throw "Expected exactly one commit for subject: $subject"
    }
    git revert --no-edit $hashes[0]
    if ($LASTEXITCODE -ne 0) {
        throw "git revert failed for subject: $subject"
    }
}
```

### 단가 데이터 롤백

1. 대상 tuple과 배포 batch ID를 확인한다.
2. 배포 런북에 기록된 batch ID, 복원 실행자, 복원 audit batch ID로 `rollback_me_capacity_tariff` 프로시저를 호출한다.
3. 경계 verifier로 old 값 복원과 단일 매칭을 확인한다.
4. 복원 audit batch가 생성됐는지 확인한다.
5. 이미 `ACTIVE`인 거래는 snapshot 단가를 유지하며, 새 승인은 복원된 DB 단가를 사용한다.

### 스키마 롤백

1. 애플리케이션 코드 롤백과 데이터 export가 끝난 뒤에만 수행한다.
2. MS 롤백 SQL로 신규 인덱스와 신규 컬럼을 제거한다.
3. MOG 롤백 SQL로 신규 인덱스와 snapshot 상태 컬럼을 제거한다.
4. 감사 테이블은 삭제하지 않고 날짜가 포함된 보존 이름으로 변경한다.
5. `DECIMAL`에서 부동소수점으로 되돌리는 변환은 자동 실행하지 않는다. 규제·정산 보존 기간 승인 후 별도 변경으로 처리한다.

## Documentation Updates

- `docs/superpowers/specs/me-capacity-based-roaming-tariff-spec.md`: 확정된 가정, 계획 링크, 구현 커밋, 실제 DB tuple.
- `docs/runbooks/me-capacity-based-roaming-tariff-rollout.md`: 백업, 정방향 배포, smoke test, 모니터링, 수동 실패 처리, rollback.
- `README.md`: 테스트 실행 방법, 필수 환경변수, 런북 링크.
- DB change ticket: MOG/MS DDL 검토 결과, batch ID, 실행자, 시행 시각, 검증 출력.
- 환경부 연동 문서: `/trade.pow/mon` 단위, `bprice/tbprice/bmon` 유지 결정, HTTPS 운영 endpoint 승인.

## Commit Units

| 순서 | 커밋 메시지 | 독립 검증 |
|---|---|---|
| 1 | `test: establish secure roaming tariff test harness` | 카드·로그 보안 단위 테스트 |
| 2 | `refactor: isolate connector runtime state` | 병렬 상태 격리 테스트 |
| 3 | `feat: resolve deterministic capacity roaming tariffs` | 단가 경계·실패 resolver 테스트 |
| 4 | `feat: persist roaming tariff authorization snapshots` | 상태·TTL·동시 바인딩 테스트 |
| 5 | `feat: apply roaming tariff during data transfer authorization` | DataTransfer 계약 테스트 |
| 6 | `feat: gate roaming start transactions` | Start 멱등·보상 테스트 |
| 7 | `feat: calculate charging amounts from tariff snapshots` | 계산·MeterValues 테스트 |
| 8 | `refactor: make environment api client stateless and configurable` | 환경부 API·HTTPS 정책 테스트 |
| 9 | `feat: finalize roaming charges and environment trade status` | Stop·전송 실패·중복 테스트 |
| 10 | `ops: add roaming tariff database rollout scripts` | DB forward/rollback round-trip |
| 11 | `test: verify roaming tariff flow and rollout` | 전체 Gradle suite와 런북 리뷰 |

## Final Verification Commands

```powershell
$env:JAVA_HOME = 'C:\Program Files\Amazon Corretto\jdk17.0.18_9'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat clean test --no-daemon --console=plain
git diff --check
rg -n "LIMIT 1|new MeRestApiClient|222\\.239\\.231\\.72|getCertKeyDictionary|getChargetType" src/main/java
rg -n "Double (slprcUpc|rechgWh|rechgAmt|prchsAmt|totWh)" src/main/java/com/bnlsoft/ocpp/rest/ms_database
```

Expected:

- `BUILD SUCCESSFUL`.
- 신규 단위·핸들러·통합 테스트가 모두 통과한다.
- 비결정 단가 쿼리, 환경부 클라이언트 직접 생성·고정 주소, 공유 인증키 map API가 0건이다.
- 과금 경로의 제거 대상 `Double` 필드가 0건이다.
- DB verifier는 승인된 모든 `business_id + company_id + roaming_idx` tuple에서 각 경계가 정확히 한 행과 매칭됨을 보고한다.

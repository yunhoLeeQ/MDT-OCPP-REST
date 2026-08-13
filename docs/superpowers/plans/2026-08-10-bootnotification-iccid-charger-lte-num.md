# BootNotification ICCID Charger Sync Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** BootNotification 수신 payload의 ICCID를 동일 충전기의 모든 `charger.lte_num` 행에 안전하게 동기화한다.

**Architecture:** 기존 `BootNotificationRequestHandler`의 펌웨어 동기화 블록을 패키지 접근 가능한 동기화 메서드로 분리한다. 이 메서드는 펌웨어와 ICCID를 독립적으로 정규화·비교하고 변경된 outlet 행만 `ChargerRepository.saveAll()`로 저장하며, MOG DB 오류를 내부에서 격리해 BootNotification 응답 흐름을 보존한다.

**Tech Stack:** Java 11, Spring Boot 2.7.5, Spring Data JPA, Gradle Wrapper, JUnit 5, Mockito, AssertJ, MariaDB/MySQL.

## Global Constraints

- ICCID 원본은 `BootNotificationRequest.getIccid()`만 사용한다. `CsmsBoot.getIccid()`는 사용하지 않는다.
- 저장하기 전에 ICCID의 앞뒤 공백을 제거한다.
- ICCID가 `null`, 빈 문자열 또는 공백 문자열이면 기존 `lte_num`을 유지한다.
- 기존 값과 다른 행만 저장하며, 같은 `stationcode + chargerid`의 모든 outlet 행을 검사한다.
- 펌웨어 동기화는 ICCID 존재 여부와 독립적으로 유지한다.
- MOG DB 조회·저장 실패는 BootNotification 승인·거절 및 응답 생성에 영향을 주지 않는다.
- 전체 ICCID는 로그나 처리 이력에 기록하지 않고 마지막 4자리만 마스킹해 기록한다.
- `charger.lte_num` 물리 컬럼은 최소 20자를 수용해야 한다. 20자 미만이면 애플리케이션 배포를 중단하고 별도 DB 마이그레이션을 먼저 적용한다.
- `TB_BOOT_TR.ICCID`, `v_csms_boot.ICCID`, BootNotification 승인·거절 정책은 변경하지 않는다.
- 기존 작업 트리의 관련 없는 수정 파일은 변경하거나 스테이징하지 않는다.

---

## File Map

| 파일 | 책임 |
|---|---|
| `build.gradle` | JUnit 5, Mockito, AssertJ가 포함된 Spring Boot 테스트 의존성과 JUnit Platform 실행 설정 추가 |
| `src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java` | 수신 ICCID 정규화, outlet별 변경 감지, 일괄 저장, 오류 격리 및 마스킹된 처리 이력 기록 |
| `src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java` | ICCID 저장 정책, 펌웨어 독립성, 변경 행 제한, 오류 격리, 응답 회귀 검증 |

다음 파일에는 필요한 매핑과 조회 메서드가 이미 있으므로 변경하지 않는다.

- `src/main/java/com/bnlsoft/ocpp/rest/mog_database/dto/Charger.java`: `lteNum` ↔ `lte_num` 매핑 보유
- `src/main/java/com/bnlsoft/ocpp/rest/mog_database/repository/ChargerRepository.java`: `findAllByStationCodeAndChargerId(String, int)` 보유

---

### Task 1: BootNotification 핸들러 테스트 기반 추가

**Files:**
- Modify: `build.gradle:36-49`
- Create: `src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java`

**Interfaces:**
- Consumes: Spring Boot 2.7.5 dependency management와 기존 `BootNotificationRequestHandler` 생성자
- Produces: JUnit 5로 실행되는 `BootNotificationRequestHandlerTest`; Task 2와 Task 3이 같은 테스트 클래스에 동작 검증을 추가한다.

- [ ] **Step 1: 변경 전 컴파일 기준선 확인**

Run:

```powershell
.\gradlew.bat compileJava
```

Expected: `BUILD SUCCESSFUL`. 실패하면 현재 작업 트리의 기존 변경 때문에 발생했는지 먼저 확인하고, 이 기능과 무관한 파일은 수정하지 않는다.

- [ ] **Step 2: 테스트 의존성과 JUnit Platform 설정 추가**

`build.gradle`의 `dependencies` 블록에 다음 의존성을 추가한다.

```groovy
testImplementation 'org.springframework.boot:spring-boot-starter-test'
```

파일 끝에 다음 설정을 추가한다.

```groovy
tasks.named('test') {
	useJUnitPlatform()
}
```

- [ ] **Step 3: 핸들러 테스트 하네스 작성**

Create `src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java`:

```java
package com.bnlsoft.ocpp.rest.service.req;

import com.bnlsoft.ocpp.rest.mog_database.repository.ChargerRepository;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbCarRepository;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbRfidCardRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.BootTRRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsCertRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusRepository;
import com.bnlsoft.ocpp.rest.service.req.common.HandlerUtility;
import com.ocpp.std.v16.req.BootNotificationRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class BootNotificationRequestHandlerTest {

    @Mock
    private CsmsCertRepository csmsCertRepository;
    @Mock
    private BootTRRepository bootTRRepository;
    @Mock
    private HandlerUtility handlerUtility;
    @Mock
    private OperRechgrStatusRepository operRechgrStatusRepository;
    @Mock
    private TbRfidCardRepository tbRfidCardRepository;
    @Mock
    private TbCarRepository tbCarRepository;
    @Mock
    private ChargerRepository chargerRepository;

    @InjectMocks
    private BootNotificationRequestHandler handler;

    @Test
    void testHarnessLoadsHandler() {
        assertThat(handler.getPayloadType()).isEqualTo(BootNotificationRequest.class);
    }
}
```

- [ ] **Step 4: 테스트 하네스 실행**

Run:

```powershell
.\gradlew.bat test --tests "com.bnlsoft.ocpp.rest.service.req.BootNotificationRequestHandlerTest.testHarnessLoadsHandler"
```

Expected: `BUILD SUCCESSFUL`, 테스트 1개 통과.

- [ ] **Step 5: 테스트 기반 커밋**

```powershell
git add -- build.gradle src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java
git commit -m "test: enable BootNotification handler unit tests"
```

---

### Task 2: ICCID와 펌웨어의 독립 동기화 구현

**Files:**
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java:3-11,76-99`
- Modify: `src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java`

**Interfaces:**
- Consumes: `ChargerRepository.findAllByStationCodeAndChargerId(String stationCode, int chargerId)`와 `Charger.getLteNum()/setLteNum(String)`
- Produces: 패키지 접근 메서드 `void syncChargerInfo(ReqHandleInfo<BootNotificationRequest> info, CsmsBoot master, BootNotificationRequest payload)`
- Produces: private 메서드 `String normalizeOptionalValue(String value)`
- Guarantees: 동기화 메서드는 예외를 호출자에게 전파하지 않는다.

- [ ] **Step 1: 핵심 저장 정책을 검증하는 실패 테스트 작성**

테스트 파일에 다음 import를 추가한다.

```java
import com.bnlsoft.ocpp.rest.mog_database.dto.Charger;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import org.junit.jupiter.api.BeforeEach;

import java.util.Arrays;
import java.util.Collections;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
```

테스트 클래스에 다음 fixture와 테스트를 추가한다.

```java
private ReqHandleInfo<BootNotificationRequest> info;
private CsmsBoot master;

@BeforeEach
void setUp() {
    info = new ReqHandleInfo<>();
    master = new CsmsBoot();
    master.setKey(CsmsBoot.Key.builder()
            .corpID("C001")
            .rechgstID("ST0001")
            .rechgrID("01")
            .build());
}

private Charger charger(int outletId, String lteNum, String softwareVersion) {
    Charger charger = new Charger();
    charger.setStationCode("ST0001");
    charger.setChargerId(1);
    charger.setOutletId(outletId);
    charger.setLteNum(lteNum);
    charger.setSoftwareVersion(softwareVersion);
    return charger;
}

@Test
void syncsTrimmedIccidToEveryOutlet() {
    String normalizedIccid = "89882110000000000001";
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid("  " + normalizedIccid + "  ");
    Charger outlet1 = charger(1, "old-1", "V1");
    Charger outlet2 = charger(2, null, "V1");
    when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
            .thenReturn(Arrays.asList(outlet1, outlet2));

    handler.syncChargerInfo(info, master, payload);

    assertThat(outlet1.getLteNum()).isEqualTo(normalizedIccid);
    assertThat(outlet2.getLteNum()).isEqualTo(normalizedIccid);
    verify(chargerRepository).saveAll(Arrays.asList(outlet1, outlet2));
}

@Test
void savesOnlyOutletRowsWhoseIccidChanged() {
    String iccid = "89882110000000000001";
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid(iccid);
    Charger unchanged = charger(1, iccid, "V1");
    Charger changed = charger(2, "old", "V1");
    when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
            .thenReturn(Arrays.asList(unchanged, changed));

    handler.syncChargerInfo(info, master, payload);

    assertThat(unchanged.getLteNum()).isEqualTo(iccid);
    assertThat(changed.getLteNum()).isEqualTo(iccid);
    verify(chargerRepository).saveAll(Collections.singletonList(changed));
}

@Test
void blankIccidDoesNotClearExistingValueOrQueryDatabase() {
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid("   ");

    handler.syncChargerInfo(info, master, payload);

    verifyNoInteractions(chargerRepository);
}

@Test
void firmwareSyncRemainsIndependentFromIccid() {
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid(" ");
    payload.setFirmwareVersion(" V2 ");
    Charger outlet = charger(1, "existing-iccid", "V1");
    when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
            .thenReturn(Collections.singletonList(outlet));

    handler.syncChargerInfo(info, master, payload);

    assertThat(outlet.getSoftwareVersion()).isEqualTo("V2");
    assertThat(outlet.getLteNum()).isEqualTo("existing-iccid");
    verify(chargerRepository).saveAll(Collections.singletonList(outlet));
}

@Test
void identicalIccidDoesNotTriggerSave() {
    String iccid = "89882110000000000001";
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid(iccid);
    Charger outlet = charger(1, iccid, "V1");
    when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
            .thenReturn(Collections.singletonList(outlet));

    handler.syncChargerInfo(info, master, payload);

    verify(chargerRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
}
```

- [ ] **Step 2: 테스트가 새 메서드 부재로 실패하는지 확인**

Run:

```powershell
.\gradlew.bat test --tests "com.bnlsoft.ocpp.rest.service.req.BootNotificationRequestHandlerTest"
```

Expected: 테스트 컴파일 단계에서 `syncChargerInfo`를 찾을 수 없다는 오류로 실패.

- [ ] **Step 3: 기존 인라인 펌웨어 블록을 동기화 메서드 호출로 교체**

`handleMessage()`의 현재 펌웨어 갱신 `try/catch` 블록을 다음 호출로 교체한다.

```java
BootNotificationRequest payload = info.getPayloadInstance();
syncChargerInfo(info, master, payload);
```

`java.util.Objects` import를 추가하고 클래스 끝의 닫는 중괄호 바로 앞에 다음 메서드를 추가한다.

```java
void syncChargerInfo(ReqHandleInfo<BootNotificationRequest> info,
                     CsmsBoot master,
                     BootNotificationRequest payload) {
    if (master == null || payload == null) {
        return;
    }

    String firmwareVersion = normalizeOptionalValue(payload.getFirmwareVersion());
    String iccid = normalizeOptionalValue(payload.getIccid());
    if (firmwareVersion == null && iccid == null) {
        return;
    }

    try {
        String stationCode = master.getKey().getRechgstID();
        int chargerId = Integer.parseInt(master.getKey().getRechgrID());
        List<Charger> chargers = chargerRepository
                .findAllByStationCodeAndChargerId(stationCode, chargerId);
        if (chargers == null || chargers.isEmpty()) {
            return;
        }

        List<Charger> changedChargers = new ArrayList<>();
        for (Charger charger : chargers) {
            boolean changed = false;
            if (firmwareVersion != null
                    && !Objects.equals(firmwareVersion, charger.getSoftwareVersion())) {
                charger.setSoftwareVersion(firmwareVersion);
                changed = true;
            }
            if (iccid != null && !Objects.equals(iccid, charger.getLteNum())) {
                charger.setLteNum(iccid);
                changed = true;
            }
            if (changed) {
                changedChargers.add(charger);
            }
        }

        if (!changedChargers.isEmpty()) {
            chargerRepository.saveAll(changedChargers);
        }
    } catch (Exception ex) {
        log.error("BootNotificationRequestHandler - charger information update failed", ex);
    }
}

private String normalizeOptionalValue(String value) {
    return StringUtils.hasText(value) ? value.trim() : null;
}
```

- [ ] **Step 4: 핵심 저장 정책 테스트 실행**

Run:

```powershell
.\gradlew.bat test --tests "com.bnlsoft.ocpp.rest.service.req.BootNotificationRequestHandlerTest"
```

Expected: `BUILD SUCCESSFUL`, Task 1과 Task 2의 테스트 전부 통과.

- [ ] **Step 5: 핵심 동기화 구현 커밋**

```powershell
git add -- src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java
git commit -m "feat: sync BootNotification ICCID to charger"
```

---

### Task 3: 실패 격리, 처리 이력, ICCID 마스킹 검증

**Files:**
- Modify: `src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java`
- Modify: `src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java`

**Interfaces:**
- Consumes: Task 2의 `syncChargerInfo(...)`와 `normalizeOptionalValue(String)`
- Produces: private 메서드 `String maskIccid(String iccid)`
- Guarantees: 대상 없음과 MOG 예외는 처리 이력에 기록되고, 전체 ICCID 문자열은 처리 이력에 포함되지 않는다.
- Guarantees: MOG 예외가 발생해도 `handleMessage()`가 기존 `RegistrationStatus.Accepted` 응답을 생성한다.

- [ ] **Step 1: 관측성과 응답 회귀에 대한 실패 테스트 작성**

테스트 파일에 다음 import를 추가한다.

```java
import com.bnlsoft.ocpp.rest.vo.RestCallRequest;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.ocpp.std.v16.conf.BootNotificationConfirmation;
import com.ocpp.std.v16.type.RegistrationStatus;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
```

테스트 클래스에 다음 테스트를 추가한다.

```java
@Test
void successProgressMasksFullIccid() {
    String iccid = "89882110000000003456";
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid(iccid);
    Charger outlet = charger(1, "old", "V1");
    when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
            .thenReturn(Collections.singletonList(outlet));

    handler.syncChargerInfo(info, master, payload);

    String progress = String.valueOf(info.getHandlerProgresses());
    assertThat(progress).contains("3456");
    assertThat(progress).doesNotContain(iccid);
}

@Test
void missingChargerRowsAreRecordedWithoutSave() {
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid("89882110000000003456");
    when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
            .thenReturn(Collections.emptyList());

    handler.syncChargerInfo(info, master, payload);

    assertThat(String.valueOf(info.getHandlerProgresses())).contains("대상 없음");
    verify(chargerRepository, never()).saveAll(org.mockito.ArgumentMatchers.any());
}

@Test
void repositoryFailureIsRecordedAndNotPropagated() {
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid("89882110000000003456");
    when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
            .thenThrow(new IllegalStateException("mog unavailable"));

    assertDoesNotThrow(() -> handler.syncChargerInfo(info, master, payload));

    String progress = String.valueOf(info.getHandlerProgresses());
    assertThat(progress).contains("업데이트 실패");
    assertThat(progress).contains("IllegalStateException");
}

@Test
void mogFailureDoesNotChangeAcceptedBootResponse() {
    BootNotificationRequest payload = new BootNotificationRequest();
    payload.setIccid("89882110000000003456");
    master.setInterval(60);
    master.setFullRechgAmt(10000);

    WSServerRequest wsRequest = new WSServerRequest();
    wsRequest.setRechgstId("ST0001");
    wsRequest.setRechgrId("01");
    RestCallRequest<BootNotificationRequest> restRequest = new RestCallRequest<>();
    restRequest.setMsgId("boot-message-id");

    info.setMaster(master);
    info.setPayload(payload);
    info.setWsReq(wsRequest);
    info.setReqBody(restRequest);

    when(chargerRepository.findAllByStationCodeAndChargerId("ST0001", 1))
            .thenThrow(new IllegalStateException("mog unavailable"));
    when(operRechgrStatusRepository.findByKey_RechgstIdAndKey_RechgrId("ST0001", "01"))
            .thenReturn(Collections.emptyList());
    when(tbRfidCardRepository.findBySid("ST0001"))
            .thenReturn(Collections.emptyList());
    when(csmsCertRepository.getCertSeq("C001", "ST0001", "01"))
            .thenReturn(0);

    assertDoesNotThrow(() -> handler.handleMessage(info));

    assertThat(info.getToWebSocketCallResult()).hasSize(1);
    BootNotificationConfirmation confirmation = (BootNotificationConfirmation)
            info.getToWebSocketCallResult().get(0).getPayload();
    assertThat(confirmation.getStatus()).isEqualTo(RegistrationStatus.Accepted);
}
```

- [ ] **Step 2: 새 처리 이력 검증이 실패하는지 확인**

Run:

```powershell
.\gradlew.bat test --tests "com.bnlsoft.ocpp.rest.service.req.BootNotificationRequestHandlerTest.successProgressMasksFullIccid" --tests "com.bnlsoft.ocpp.rest.service.req.BootNotificationRequestHandlerTest.missingChargerRowsAreRecordedWithoutSave" --tests "com.bnlsoft.ocpp.rest.service.req.BootNotificationRequestHandlerTest.repositoryFailureIsRecordedAndNotPropagated"
```

Expected: 처리 이력이 아직 추가되지 않아 assertion 실패.

- [ ] **Step 3: 대상 없음, 성공, 실패 처리 이력과 마스킹 추가**

Task 2에서 작성한 `syncChargerInfo()`의 대상 없음 분기, 저장 성공 분기, 예외 분기를 다음 내용으로 확장한다.

```java
if (chargers == null || chargers.isEmpty()) {
    log.warn("BootNotification charger update target not found: stationCode={}, chargerId={}",
            stationCode, chargerId);
    info.addHandlerProgressInfo("충전기 정보[CHARGER] 업데이트 대상 없음",
            "stationCode=" + stationCode + ", chargerId=" + chargerId);
    return;
}
```

```java
if (!changedChargers.isEmpty()) {
    chargerRepository.saveAll(changedChargers);
    String progress = "변경 행 수: " + changedChargers.size();
    if (iccid != null) {
        progress += ", ICCID: " + maskIccid(iccid);
    }
    info.addHandlerProgressInfo("충전기 정보[CHARGER] 업데이트", progress);
}
```

```java
} catch (Exception ex) {
    log.error("BootNotificationRequestHandler - charger information update failed", ex);
    info.addHandlerProgressInfo("충전기 정보[CHARGER] 업데이트 실패",
            ex.getClass().getSimpleName());
}
```

클래스 끝에 다음 마스킹 메서드를 추가한다.

```java
private String maskIccid(String iccid) {
    int visibleLength = Math.min(4, iccid.length());
    return "****" + iccid.substring(iccid.length() - visibleLength);
}
```

- [ ] **Step 4: 관측성과 응답 회귀 테스트 실행**

Run:

```powershell
.\gradlew.bat test --tests "com.bnlsoft.ocpp.rest.service.req.BootNotificationRequestHandlerTest"
```

Expected: `BUILD SUCCESSFUL`; 전체 ICCID 비노출, 대상 없음 기록, 예외 격리, Accepted 응답 유지 테스트 통과.

- [ ] **Step 5: 오류 격리와 관측성 커밋**

```powershell
git add -- src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java
git commit -m "test: cover ICCID sync failure isolation"
```

---

### Task 4: 전체 검증과 DB 배포 조건 확인

**Files:**
- Verify only: `build.gradle`
- Verify only: `src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java`
- Verify only: `src/test/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandlerTest.java`
- Verify only: MOG DB `charger.lte_num` 메타데이터

**Interfaces:**
- Consumes: Task 1~3의 테스트 및 구현
- Produces: 테스트 통과 증거와 `lte_num` 20자 수용 여부 확인 결과

- [ ] **Step 1: 기능 테스트 단독 실행**

Run:

```powershell
.\gradlew.bat test --tests "com.bnlsoft.ocpp.rest.service.req.BootNotificationRequestHandlerTest"
```

Expected: `BUILD SUCCESSFUL`, `BootNotificationRequestHandlerTest` 전체 통과.

- [ ] **Step 2: 전체 프로젝트 테스트 실행**

Run:

```powershell
.\gradlew.bat clean test
```

Expected: `BUILD SUCCESSFUL`, 실패 테스트 0개.

- [ ] **Step 3: 배포 산출물 빌드 확인**

Run:

```powershell
.\gradlew.bat build
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: MOG DB 컬럼 길이 확인**

운영 배포 대상과 같은 MOG DB 연결에서 다음 SQL을 실행한다.

```sql
SELECT DATA_TYPE,
       CHARACTER_MAXIMUM_LENGTH,
       IS_NULLABLE
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'charger'
  AND COLUMN_NAME = 'lte_num';
```

Expected: 정확히 1행이며 `CHARACTER_MAXIMUM_LENGTH >= 20`.

- 결과가 20 이상이면 애플리케이션 배포를 진행한다.
- 결과가 없거나 20 미만이면 애플리케이션 배포를 중단한다. 이 저장소에는 DB 마이그레이션 프레임워크가 없으므로 MOG DB 관리 절차로 컬럼을 20자 이상으로 확장한 뒤 SQL을 다시 실행한다.

- [ ] **Step 5: 전체 ICCID 로그 노출 여부 정적 확인**

Run:

```powershell
rg -n "getIccid\(\)|ICCID|iccid" src/main/java/com/bnlsoft/ocpp/rest/service/req/BootNotificationRequestHandler.java
```

Expected: 수신·비교·마스킹 코드만 표시되고, `payload.getIccid()` 또는 정규화된 ICCID 전체를 로그 인자로 전달하는 코드가 없다.

- [ ] **Step 6: 변경 파일과 공백 오류 확인**

Run:

```powershell
git diff --check
git status --short
```

Expected: `git diff --check` 출력 없음. 이 기능의 커밋 대상은 `build.gradle`, `BootNotificationRequestHandler.java`, `BootNotificationRequestHandlerTest.java`뿐이며 기존 사용자 변경 파일은 그대로 유지된다.

---

## Acceptance Checklist

- [ ] BootNotification의 payload ICCID가 앞뒤 공백 제거 후 저장된다.
- [ ] 동일 충전기의 모든 outlet 행이 검사되고 변경된 행만 저장된다.
- [ ] 빈 ICCID는 기존 `lte_num`을 삭제하지 않는다.
- [ ] 동일 ICCID는 불필요한 저장을 발생시키지 않는다.
- [ ] 펌웨어와 ICCID 동기화가 서로 독립적으로 동작한다.
- [ ] 대상 없음과 MOG DB 오류가 처리 이력에 기록된다.
- [ ] MOG DB 오류가 BootNotification 응답 상태를 변경하지 않는다.
- [ ] 전체 ICCID가 로그와 처리 이력에 노출되지 않는다.
- [ ] `charger.lte_num`이 최소 20자를 수용한다.
- [ ] 기능 테스트, 전체 테스트, 빌드가 모두 성공한다.

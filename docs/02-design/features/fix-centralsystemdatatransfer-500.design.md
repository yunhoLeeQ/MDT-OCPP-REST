# Design: fix-centralsystemdatatransfer-500

> CentralSystemDataTransfer CALLRESULT 처리 500 에러 수정 — Option B (전용 핸들러 분리)

---

## Context Anchor

| 항목 | 내용 |
|------|------|
| **WHY** | QR 인증 흐름에서 서버 500 에러로 충전 세션이 비정상 종료되는 운영 장애 발생 |
| **WHO** | NUROM041 충전소, MODERNTEC 급속충전기, QR 인증 사용자 |
| **RISK** | NPE 미수정 시 모든 CentralSystemDataTransfer CALLRESULT가 500으로 실패 |
| **SUCCESS** | `/callresult/centralsystemdatatransfer/` 요청이 200 OK로 정상 처리됨 |
| **SCOPE** | `OcppResultHandlerRegistry.java` NPE 수정 + 신규 `CentralSystemDataTransferConfirmationHandler.java` 생성 |

---

## 1. 선택 설계안: Option B — 전용 핸들러 분리

### 1.1 현재 구조의 문제

```
OcppResultHandlerRegistry.initFlows()
  └─ confTypeOf(DataTransferConfirmation.class)
       └─ 첫 번째 매치: ChargePointDataTransfer  ← 여기만 등록됨
       └─ CentralSystemDataTransfer              ← 미등록! → handler = null → NPE
```

### 1.2 수정 후 구조

```
OcppResultHandlerRegistry.initFlows()
  ├─ DataTransferConfirmationHandler
  │    └─ confTypeOf() → ChargePointDataTransfer  (기존 유지)
  └─ CentralSystemDataTransferConfirmationHandler  (신규)
       └─ getPayloadType() → DataTransferConfirmation.class
       └─ supportedActions override → [CentralSystemDataTransfer]  (명시)
```

---

## 2. 수정 파일 목록

| 파일 | 유형 | 수정 내용 |
|------|------|----------|
| `OcppResultHandlerRegistry.java` | 수정 | `handleMessage()` NPE 방어 (early return) |
| `CentralSystemDataTransferConfirmationHandler.java` | 신규 | CentralSystem 전용 CALLRESULT 핸들러 |

---

## 3. 상세 설계

### 3.1 `OcppResultHandlerRegistry.handleMessage()` — NPE 수정

**현재 코드** (`OcppResultHandlerRegistry.java:56~59`):
```java
WebSocketInitiatedOcppConfHandler<T> handler = handlers.get(info.getOcppAction());
if (handler == null)
    info.addToCallError(ErrorCode.ProtocolError, "handler not found : action = " + info.getWsReq().getActionSimpleName(), null);
info.setHandler(handler.getClass().getCanonicalName()); // NPE 발생 지점
```

**수정 후**:
```java
WebSocketInitiatedOcppConfHandler<T> handler = handlers.get(info.getOcppAction());
if (handler == null) {
    log.warn("handler not found : action = {}", info.getWsReq().getActionSimpleName());
    info.addToCallError(ErrorCode.ProtocolError,
        "handler not found : action = " + info.getWsReq().getActionSimpleName(), null);
    return; // early return — NPE 방지
}
info.setHandler(handler.getClass().getCanonicalName());
```

### 3.2 `CentralSystemDataTransferConfirmationHandler` — 신규 생성

**위치**: `src/main/java/com/bnlsoft/ocpp/rest/service/conf/CentralSystemDataTransferConfirmationHandler.java`

**역할**:
- `CentralSystemDataTransfer` Action의 CALLRESULT(충전기 → 서버 응답)를 처리
- 현재는 수신 확인만 수행 (no-op), 향후 messageId별 후처리 로직 추가 가능

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class CentralSystemDataTransferConfirmationHandler
        implements WebSocketInitiatedOcppConfHandler<DataTransferConfirmation>
{
    @Override
    public Class<DataTransferConfirmation> getPayloadType()
    {
        return DataTransferConfirmation.class;
    }

    @Override
    public OcppAction getSupportedAction()
    {
        return OcppAction.CentralSystemDataTransfer;
    }

    @Override
    public void handleMessage(ResultHandleInfo<DataTransferConfirmation> info)
    {
        DataTransferConfirmation payload = info.getPayloadInstance();
        log.debug("CentralSystemDataTransfer CALLRESULT 수신: action={}, status={}",
            info.getOcppAction(), payload != null ? payload.getStatus() : "null");
    }
}
```

### 3.3 `WebSocketInitiatedOcppConfHandler` 인터페이스 — `getSupportedAction()` 추가

**위치**: `src/main/java/com/bnlsoft/ocpp/rest/service/WebSocketInitiatedOcppConfHandler.java`

현재 `initFlows()`는 `confTypeOf()`로 action을 결정합니다. 두 핸들러가 동일 confType을 가질 때 충돌을 해소하기 위해, 핸들러가 자신의 action을 직접 명시하는 메서드를 추가합니다.

```java
public interface WebSocketInitiatedOcppConfHandler<T extends OcppConfMessage>
{
    Class<T> getPayloadType();

    void handleMessage(ResultHandleInfo<T> info);

    // 기본 구현: confTypeOf()로 action 결정 (기존 핸들러 호환성 유지)
    default OcppAction getSupportedAction() {
        return OcppAction.confTypeOf(getPayloadType());
    }

    default boolean isChargerMasterRequired(ResultHandleInfo<T> info) {
        return true;
    }
}
```

### 3.4 `OcppResultHandlerRegistry.initFlows()` — `getSupportedAction()` 사용

```java
@PostConstruct
void initFlows()
{
    Map<OcppAction, WebSocketInitiatedOcppConfHandler> map = new HashMap<>();
    applicationContext.getBeansOfType(WebSocketInitiatedOcppConfHandler.class).values().forEach(h ->
    {
        OcppAction action = h.getSupportedAction(); // confTypeOf() 대신 getSupportedAction() 사용
        if (action != null)
            map.put(action, h);
    });
    this.handlers = Collections.unmodifiableMap(map);
}
```

---

## 4. 클래스 관계도

```
WebSocketInitiatedOcppConfHandler<T>  (interface)
  ├─ getPayloadType()
  ├─ handleMessage()
  └─ getSupportedAction()  ← default: confTypeOf(getPayloadType())
       │
       ├─ DataTransferConfirmationHandler
       │    └─ getSupportedAction() → ChargePointDataTransfer  (default 사용)
       │
       └─ CentralSystemDataTransferConfirmationHandler  [신규]
            └─ getSupportedAction() → CentralSystemDataTransfer  (override)

OcppResultHandlerRegistry
  └─ initFlows(): h.getSupportedAction() → map.put(action, h)
  └─ handleMessage(): handler == null → log.warn + return  (NPE 방어)
```

---

## 5. 기존 핸들러 호환성

`getSupportedAction()`의 default 구현(`confTypeOf(getPayloadType())`)으로 **기존 18개 핸들러는 수정 없이 동작**.

| 핸들러 | 변경 필요 |
|--------|----------|
| `DataTransferConfirmationHandler` | 없음 (ChargePointDataTransfer → default 유지) |
| `ResetConfirmationHandler` 등 17개 | 없음 |
| `CentralSystemDataTransferConfirmationHandler` | 신규 생성 (override) |

---

## 6. 구현 순서

```
Module 1: NPE 방어 (5분)
  └─ OcppResultHandlerRegistry.handleMessage() — early return 추가

Module 2: 인터페이스 확장 (5분)
  └─ WebSocketInitiatedOcppConfHandler — getSupportedAction() default 추가

Module 3: Registry 수정 (5분)
  └─ initFlows() — getSupportedAction() 사용으로 변경

Module 4: 전용 핸들러 생성 (10분)
  └─ CentralSystemDataTransferConfirmationHandler 신규 생성
```

---

## 7. 검증 포인트

| 검증 항목 | 방법 |
|----------|------|
| NPE 미발생 | 서버 재기동 후 로그 확인 |
| `CentralSystemDataTransfer` 핸들러 등록 확인 | DEBUG 로그: `initFlows` 후 handlers Map 내용 |
| `/callresult/centralsystemdatatransfer/` 200 OK | 실 충전기 QR 인증 테스트 또는 curl 시뮬레이션 |
| `ChargePointDataTransfer` 정상 동작 | 기존 충전기 주도 DataTransfer 회귀 확인 |

---

*Design 작성일: 2026-04-17*  
*담당: yunho*  
*선택 설계안: Option B — 전용 핸들러 분리*

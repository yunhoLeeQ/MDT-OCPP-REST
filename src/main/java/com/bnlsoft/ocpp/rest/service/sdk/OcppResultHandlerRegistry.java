package com.bnlsoft.ocpp.rest.service.sdk;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.alert_service.service.AlertService;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.ErrorCode;
import com.ocpp.std.v16.type.OcppAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@SuppressWarnings({"rawtypes", "unchecked"})
@Slf4j
@Service
@Scope(value = "prototype")
@RequiredArgsConstructor
public class OcppResultHandlerRegistry
{
    private final ApplicationContext applicationContext;
    private final CsmsBootRepository csmsBootRepository;
    private final WebSocketServerRestClient webSocketServerRestClient;
    private final AlertService alertService;
    private Map<OcppAction, WebSocketInitiatedOcppConfHandler> handlers;

    @PostConstruct
    void initFlows()
    {
        Map<OcppAction, WebSocketInitiatedOcppConfHandler> map = new HashMap<>();
        applicationContext.getBeansOfType(WebSocketInitiatedOcppConfHandler.class).values().forEach(h ->
        {
            OcppAction action = h.getSupportedAction();
            if (action != null)
                map.put(action, h);
        });
        this.handlers = Collections.unmodifiableMap(map);
    }

    public <T extends OcppConfMessage> void handleMessage(ResultHandleInfo<T> info)
    {
        log.debug("before");
        log.debug(ServerConfig.packPretty(info));

        WebSocketInitiatedOcppConfHandler<T> handler = handlers.get(info.getOcppAction());
        if (handler == null) {
            log.warn("handler not found : action = {}", info.getWsReq().getActionSimpleName());
            info.addToCallError(ErrorCode.ProtocolError, "handler not found : action = " + info.getWsReq().getActionSimpleName(), null);
            return;
        }
        info.setHandler(handler.getClass().getCanonicalName());

        CsmsBoot master = getRechgMaster(csmsBootRepository, info.getWsReq()).orElse(null);
        info.setMaster(master);
        if(master == null && handler.isChargerMasterRequired(info))
        {
            info.addToCallError(ErrorCode.InternalError, "충전기 마스터 정보를 찾을 수 없습니다.", "ChargerIdentity : " + info.getRechgstId() + info.getRechgrId());
        }

        try
        {
            /// 충전기 온라인 상태 갱신
            alertService.updateChargerOnlineStatus(info);
            handler.handleMessage(info);
            Optional.ofNullable(info.getToWebSocketCall()).orElse(Collections.emptyList()).forEach(webSocketServerRestClient::call);
            Optional.ofNullable(info.getToWebSocketCallResult()).orElse(Collections.emptyList()).forEach(r -> webSocketServerRestClient.callResult(info.getWsReq(), r));
        }
        catch(Throwable t)
        {
            info.addToCallError(ErrorCode.InternalError, t.getMessage(), t);
        }
        Optional.ofNullable(info.getToWebSocketCallError()).orElse(Collections.emptyList()).forEach(r -> webSocketServerRestClient.callError(info.getWsReq(), r));

        info.setEndTime(ServerConfig.now());
        log.debug("after");
        log.debug(ServerConfig.packPretty(info));
    }

    private Optional<CsmsBoot> getRechgMaster(CsmsBootRepository csmsBootRepository, WSServerRequest req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId());
    }
}

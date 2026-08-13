package com.bnlsoft.ocpp.rest.service.sdk;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import javax.annotation.PostConstruct;

import com.bnlsoft.ocpp.rest.alert_service.service.AlertService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.ErrorCode;
import com.ocpp.std.v16.type.OcppAction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@SuppressWarnings({"rawtypes", "unchecked"})
@Slf4j
@Service
@Scope(value = "prototype")
@RequiredArgsConstructor
public class OcppReqHandlerRegistry
{
    private final ApplicationContext applicationContext;
    private final CsmsBootRepository csmsBootRepository;
    private final WebSocketServerRestClient webSocketServerRestClient;
    private final AlertService alertService;
    private Map<OcppAction, WebSocketInitiatedOcppReqHandler> handlers;

    @PostConstruct
    void initFlows()
    {
        Map<OcppAction, WebSocketInitiatedOcppReqHandler> map = new HashMap<>();
        applicationContext.getBeansOfType(WebSocketInitiatedOcppReqHandler.class).values().forEach(h ->
        {
            OcppAction action = OcppAction.reqTypeOf(h.getPayloadType());
            map.put(action, h);
        });
        this.handlers = Collections.unmodifiableMap(map);
    }

    public <T extends OcppReqMessage> void handleMessage(ReqHandleInfo<T> info)
    {
        log.debug("before");
        log.debug(ServerConfig.packPretty(info));

        WebSocketInitiatedOcppReqHandler<T> handler = handlers.get(info.getOcppAction());
        if (handler == null)
        {
            info.addToCallError(ErrorCode.ProtocolError, "handler not found : action = " + info.getWsReq().getActionSimpleName(), null);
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
            Objects.requireNonNull(handler, "handler not found : action = " + info.getWsReq().getActionSimpleName());
            /// 충전기 온라인 상태 갱신
            alertService.updateChargerOnlineStatus(info);
            handler.handleMessage(info);
            Optional.ofNullable(info.getToWebSocketCallResult()).orElse(Collections.emptyList()).forEach(r -> webSocketServerRestClient.callResult(info.getWsReq(), r));
//            try
//            {
//                Thread.sleep(1000);
//            }
//            catch(Throwable ignore)
//            {}
            Optional.ofNullable(info.getToWebSocketCall()).orElse(Collections.emptyList()).forEach(webSocketServerRestClient::call);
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

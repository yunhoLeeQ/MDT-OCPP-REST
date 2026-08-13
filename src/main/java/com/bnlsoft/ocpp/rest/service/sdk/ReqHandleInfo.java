package com.bnlsoft.ocpp.rest.service.sdk;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.vo.RestCallRequest;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.ErrorCode;
import com.ocpp.std.v16.type.OcppAction;
import lombok.Data;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Data
public class ReqHandleInfo<T extends OcppReqMessage>
{
    private String requestURI;
    private Object requestBody;
    private String controllerPath;
    private ZonedDateTime startTime;
    private WSServerRequest wsReq;
    private RestCallRequest<T> reqBody;

    private OcppAction action;
    private T payload;
    private String handler;
    private Map<String, Object> handleAdditioinalInfos;
    private boolean handlerError = false;
    private List<Map<String, Object>> handlerProgresses;
    private CsmsBoot master;

    private List<WebSocketRestRequest<OcppMessage>> toWebSocketCall;
    private List<WebSocketRestRequest<OcppMessage>> toWebSocketCallResult;
    private List<WebSocketRestRequest<OcppMessage>> toWebSocketCallError;
    private ZonedDateTime endTime;

    public void addToCall(WebSocketRestRequest<OcppMessage> req)
    {
        (toWebSocketCall == null ? toWebSocketCall = new ArrayList<>() : toWebSocketCall).add(req);
    }

    public void addToCallResult(WebSocketRestRequest<OcppMessage> req)
    {
        (toWebSocketCallResult == null ? toWebSocketCallResult = new ArrayList<>() : toWebSocketCallResult).add(req);
    }

    public void addToCallError(ErrorCode errorCode, String description, Object detail)
    {
        Map<String, Object> body = new HashMap<>();
        body.put("msgId", getMsgId());
        body.put("errorCode", errorCode);
        body.put("description", description);
        body.put("detail", ServerConfig.packPayload(detail));
        WebSocketRestRequest<OcppMessage> req = WebSocketRestRequest.builder()
                .rechgstId(getRechgstId())
                .rechgrId(getRechgrId())
                .msgId(getMsgId())
                .payload(null)
                .requestBody(body)
                .build();

        (toWebSocketCallError == null ? toWebSocketCallError = new ArrayList<>() : toWebSocketCallError).add(req);
        handlerError = true;
    }

    public void addHandleAdditionalInfo(String key, Object value)
    {
        (handleAdditioinalInfos == null ? handleAdditioinalInfos = new HashMap<>() : handleAdditioinalInfos).put(key, value);
    }

    public Object getHandleAdditionaInfo(String key)
    {
        return Optional.ofNullable(handleAdditioinalInfos).map( m -> m.get(key)).orElse(null);
    }

    public void addHandlerProgressInfo(String key)
    {
        addHandlerProgressInfo(key, "");
    }

    public void addHandlerProgressInfo(String key, Object value)
    {
        Map<String, Object> data = new HashMap<>();
        data.put(key, value);
        (handlerProgresses == null ? handlerProgresses = new ArrayList<>() : handlerProgresses).add(data);
    }

    public OcppAction getOcppAction()
    {
        return action == null ? action = OcppAction.simpleNameOf(wsReq.getActionSimpleName()) : action;
    }

    @SuppressWarnings("unchecked")
    public T getPayloadInstance()
    {
        return payload == null ? payload = (T) ServerConfig.unpackPayload(reqBody.getPayload(), getOcppAction().getReqType()) : payload;
    }

    public String getRechgstId()
    {
        return Optional.ofNullable(wsReq).map(WSServerRequest::getRechgstId).orElse("");
    }

    public String getRechgrId()
    {
        return Optional.ofNullable(wsReq).map(WSServerRequest::getRechgrId).orElse("");
    }

    public String getMsgId()
    {
        return Optional.ofNullable(reqBody).map(RestCallRequest::getMsgId).orElse("");
    }
}

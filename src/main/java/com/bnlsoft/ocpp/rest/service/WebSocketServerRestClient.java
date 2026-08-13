package com.bnlsoft.ocpp.rest.service;

import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.Nullable;

public interface WebSocketServerRestClient
{
    ResponseEntity<?> post(String url, @Nullable Object request, Class<?> responseType, Object... uriVariables);
    ResponseEntity<?> get(String url, Class<?> responseType);
    ResponseEntity<?> callWebSocketStatus();
    ResponseEntity<?> call(WebSocketRestRequest<OcppMessage> reqBody);
    ResponseEntity<?> callResult(WSServerRequest wsReq, WebSocketRestRequest<OcppMessage> reqBody);
    ResponseEntity<?> callError(WSServerRequest wsReq, WebSocketRestRequest<OcppMessage> reqBody);
}

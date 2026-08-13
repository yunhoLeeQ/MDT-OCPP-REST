package com.bnlsoft.ocpp.rest.service.impl;

import com.bnlsoft.ocpp.config.OcppWebSocketConfigProperties;
import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.service.RestErrorResponse;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DefaultWebSocketServerRestClient implements WebSocketServerRestClient
{
    private final RestTemplate restTemplate;
    private final OcppWebSocketConfigProperties ocppWebSocketConfigProperties;
    private final Logger log = LoggerFactory.getLogger("com.bnlsoft.ocpp.rest");

    @Override
    public ResponseEntity<?> post(String url, Object request, Class<?> responseType, Object... uriVariables)
    {
        try
        {
            return restTemplate.postForEntity(url, request, responseType);
        }
        catch(HttpServerErrorException e)
        {
            return ResponseEntity.status(e.getStatusCode()).body(new RestErrorResponse(e));
        }
        catch(HttpClientErrorException e)
        {
            return ResponseEntity.status(e.getStatusCode()).body(new RestErrorResponse(e));
        }
        catch(Throwable t)
        {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("WebSocket Server Rest API [" + url + "] Call Error : " + t.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> get(String url, Class<?> responseType)
    {
        try
        {
            return restTemplate.getForEntity(url, responseType);
        }
        catch(HttpServerErrorException e)
        {
            return ResponseEntity.status(e.getStatusCode()).body(new RestErrorResponse(e));
        }
        catch(HttpClientErrorException e)
        {
            return ResponseEntity.status(e.getStatusCode()).body(new RestErrorResponse(e));
        }
        catch(Throwable t)
        {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("WebSocket Server Rest API [" + url + "] Call Error : " + t.getMessage());
        }
    }

    @Override
    public ResponseEntity<?> callWebSocketStatus()
    {

        String endpoint = ocppWebSocketConfigProperties.getURI("/wsconns/");
        ResponseEntity<?> wsResponse = get(endpoint, String.class);

        log.info("WebSocket Server 호출 : [GET]" + endpoint);
        log.info("Response Status Code : " + wsResponse.getStatusCode());
        log.info("Response Body : " + wsResponse.getBody());

        return wsResponse;
    }

    @Override
    public ResponseEntity<?> call(WebSocketRestRequest<OcppMessage> reqBody)
    {
        String path = String.format("rechgstId/%s/rechgrId/%s", reqBody.getRechgstId(), reqBody.getRechgrId()) + "/call/";
        String endpoint = ocppWebSocketConfigProperties.getURI(path);

        Map<String, Object> body = new HashMap<>();
        body.put("msgId", reqBody.getMsgId());
        body.put("action", reqBody.getAction().name().toLowerCase());
        body.put("payload", ServerConfig.packPayload(reqBody.getPayload(), true));

        reqBody.setRequestBody(body);
        reqBody.setEndpoint(endpoint);
        reqBody.setResponse(post(endpoint, body, String.class));
        return null;
    }

    @Override
    public ResponseEntity<?> callResult(WSServerRequest wsReq, WebSocketRestRequest<OcppMessage> reqBody)
    {
        String path = String.format("rechgstId/%s/rechgrId/%s", wsReq.getRechgstId(), wsReq.getRechgrId()) + "/callresult/";
        String endpoint = ocppWebSocketConfigProperties.getURI(path);

        Map<String, Object> body = new HashMap<>();
        body.put("msgId", reqBody.getMsgId());
        body.put("action", reqBody.getPayload().getClass().getSimpleName().toLowerCase());
        body.put("payload", ServerConfig.packPayload(reqBody.getPayload(), true));

        reqBody.setRequestBody(body);
        reqBody.setEndpoint(endpoint);
        reqBody.setResponse(post(endpoint, body, String.class));
        return null;
    }

    @Override
    public ResponseEntity<?> callError(WSServerRequest wsReq, WebSocketRestRequest<OcppMessage> reqBody)
    {
        String path = String.format("rechgstId/%s/rechgrId/%s", wsReq.getRechgstId(), wsReq.getRechgrId()) + "/callerror/";
        String endpoint = ocppWebSocketConfigProperties.getURI(path);

        Map<String, Object> body = reqBody.getRequestBody();

        reqBody.setEndpoint(endpoint);
        reqBody.setResponse(post(endpoint, body, String.class));
        return null;
    }
}

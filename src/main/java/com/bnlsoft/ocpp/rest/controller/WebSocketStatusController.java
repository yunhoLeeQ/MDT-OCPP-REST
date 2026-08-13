package com.bnlsoft.ocpp.rest.controller;

import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/wsstatus/")
@RequiredArgsConstructor
public class WebSocketStatusController
{
    private final WebSocketServerRestClient webSocketServerRestClient;

    @GetMapping
    public  ResponseEntity<?> getWebSocketStatus()
    {
        // WebSocket 서버 호출 하여 응답
        return webSocketServerRestClient.callWebSocketStatus();
    }
}

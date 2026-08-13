package com.bnlsoft.ocpp.rest.controller;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.service.sdk.OcppReqHandlerRegistry;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.RestCallRequest;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.ocpp.std.v16.OcppReqMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/rechgstId/{rechgstId}/rechgrId/{rechgrId}/call/{actionSimpleName}/")
@RequiredArgsConstructor
public class OcppCallController
{
    private final OcppReqHandlerRegistry registry;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @PostMapping
    public <T extends OcppReqMessage> void postCall(@ModelAttribute WSServerRequest wsReq, @RequestBody RestCallRequest<T> reqBody)
    {
        ReqHandleInfo info = new ReqHandleInfo();
        info.setRequestURI(String.format("[POST] /rechgstid/%s/rechgrId/%s/call/%s/",wsReq.getRechgstId(), wsReq.getRechgrId(), wsReq.getActionSimpleName()));
        info.setControllerPath(this.getClass().getCanonicalName() + ".postCall");
        info.setWsReq(wsReq);
        info.setReqBody(reqBody);
        info.setStartTime(ServerConfig.now());
        
        registry.handleMessage(info);
    }
}

package com.bnlsoft.ocpp.rest.controller;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.service.sdk.OcppResultHandlerRegistry;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.bnlsoft.ocpp.rest.vo.RestCallResultRequest;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.ocpp.std.v16.OcppConfMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/rechgstId/{rechgstId}/rechgrId/{rechgrId}/callresult/{actionSimpleName}/")
@RequiredArgsConstructor
public class OcppCallResultController
{
    private final OcppResultHandlerRegistry registry;

    @SuppressWarnings({"rawtypes", "unchecked"})
    @PostMapping
    public <T extends OcppConfMessage> void postCallResult(@ModelAttribute WSServerRequest wsReq, @RequestBody RestCallResultRequest<T> reqBody)
    {
        ResultHandleInfo info = new ResultHandleInfo();
        info.setRequestURI(String.format("[POST] /rechgstid/%s/rechgrId/%s/callresult/%s/",wsReq.getRechgstId(), wsReq.getRechgrId(), wsReq.getActionSimpleName()));
        info.setControllerPath(this.getClass().getCanonicalName() + ".postCallResult");
        info.setWsReq(wsReq);
        info.setReqBody(reqBody);
        info.setStartTime(ServerConfig.now());

        registry.handleMessage(info);
    }
}

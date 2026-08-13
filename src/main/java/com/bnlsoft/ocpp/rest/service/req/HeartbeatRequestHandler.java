package com.bnlsoft.ocpp.rest.service.req;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.alert_service.service.AlertService;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.HeartbeatConfirmation;
import com.ocpp.std.v16.req.HeartbeatRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class HeartbeatRequestHandler implements WebSocketInitiatedOcppReqHandler<HeartbeatRequest>
{
    @Autowired
    private AlertService alertService;

    @Override
    public Class<HeartbeatRequest> getPayloadType()
    {
        return HeartbeatRequest.class;
    }

    @Override
    public boolean isChargerMasterRequired(ReqHandleInfo<HeartbeatRequest> info)
    {
        return false;
    }

    @Override
    public void handleMessage(ReqHandleInfo<HeartbeatRequest> info)
    {

        // 웹소켓으로 전송할 메세지 추가
        HeartbeatConfirmation conf = new HeartbeatConfirmation();
        conf.setCurrentTime(ServerConfig.now());
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }
}

package com.bnlsoft.ocpp.rest.service.req;

import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.DiagnosticsStatusNotificationConfirmation;
import com.ocpp.std.v16.req.DiagnosticsStatusNotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiagnosticsStatusNotificationRequestHandler implements WebSocketInitiatedOcppReqHandler<DiagnosticsStatusNotificationRequest>
{
    @Override
    public Class<DiagnosticsStatusNotificationRequest> getPayloadType()
    {
        return DiagnosticsStatusNotificationRequest.class;
    }

    @Override
    public void handleMessage(ReqHandleInfo<DiagnosticsStatusNotificationRequest> info)
    {
        // 현재 처리하는 내용 없음

        // 웹소켓으로 전송할 메세지 추가
        DiagnosticsStatusNotificationConfirmation conf = new DiagnosticsStatusNotificationConfirmation();
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }
}

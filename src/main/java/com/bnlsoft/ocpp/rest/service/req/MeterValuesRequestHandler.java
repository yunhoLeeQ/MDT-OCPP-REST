package com.bnlsoft.ocpp.rest.service.req;

import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.MeterValuesConfirmation;
import com.ocpp.std.v16.req.MeterValuesRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MeterValuesRequestHandler implements WebSocketInitiatedOcppReqHandler<MeterValuesRequest>
{
    @Override
    public Class<MeterValuesRequest> getPayloadType()
    {
        return MeterValuesRequest.class;
    }

    @Override
    public void handleMessage(ReqHandleInfo<MeterValuesRequest> info)
    {
        // 현재 처리하는 내용 없음

        // 웹소켓으로 전송할 메세지 추가
        MeterValuesConfirmation conf = new MeterValuesConfirmation();
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }
}

package com.bnlsoft.ocpp.rest.service.conf;

import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.conf.DataTransferConfirmation;
import com.ocpp.std.v16.type.OcppAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CentralSystemDataTransferConfirmationHandler
        implements WebSocketInitiatedOcppConfHandler<DataTransferConfirmation>
{
    @Override
    public Class<DataTransferConfirmation> getPayloadType()
    {
        return DataTransferConfirmation.class;
    }

    @Override
    public OcppAction getSupportedAction()
    {
        return OcppAction.CentralSystemDataTransfer;
    }

    @Override
    public void handleMessage(ResultHandleInfo<DataTransferConfirmation> info)
    {
        DataTransferConfirmation payload = info.getPayloadInstance();
        log.debug("CentralSystemDataTransfer CALLRESULT 수신: msgId={}, status={}",
            info.getMsgId(), payload != null ? payload.getStatus() : "null");
    }
}

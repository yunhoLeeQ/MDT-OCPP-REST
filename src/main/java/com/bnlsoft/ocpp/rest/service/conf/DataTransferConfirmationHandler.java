package com.bnlsoft.ocpp.rest.service.conf;

import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.conf.DataTransferConfirmation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataTransferConfirmationHandler implements WebSocketInitiatedOcppConfHandler<DataTransferConfirmation>
{
    @Override
    public Class<DataTransferConfirmation> getPayloadType()
    {
        return DataTransferConfirmation.class;
    }

    @Override
    public void handleMessage(ResultHandleInfo<DataTransferConfirmation> info)
    {
        DataTransferConfirmation payload = info.getPayloadInstance();
    }
}

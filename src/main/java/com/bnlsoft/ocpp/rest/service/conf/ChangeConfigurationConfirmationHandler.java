package com.bnlsoft.ocpp.rest.service.conf;

import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.conf.ChangeConfigurationConfirmation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangeConfigurationConfirmationHandler implements WebSocketInitiatedOcppConfHandler<ChangeConfigurationConfirmation>
{
    @Override
    public Class<ChangeConfigurationConfirmation> getPayloadType()
    {
        return ChangeConfigurationConfirmation.class;
    }

    @Override
    public void handleMessage(ResultHandleInfo<ChangeConfigurationConfirmation> info)
    {

    }
}

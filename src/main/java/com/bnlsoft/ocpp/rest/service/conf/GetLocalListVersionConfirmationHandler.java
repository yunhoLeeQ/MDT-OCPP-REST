package com.bnlsoft.ocpp.rest.service.conf;

import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.conf.GetLocalListVersionConfirmation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetLocalListVersionConfirmationHandler implements WebSocketInitiatedOcppConfHandler<GetLocalListVersionConfirmation>
{
    @Override
    public Class<GetLocalListVersionConfirmation> getPayloadType()
    {
        return GetLocalListVersionConfirmation.class;
    }

    @Override
    public void handleMessage(ResultHandleInfo<GetLocalListVersionConfirmation> info)
    {

    }
}

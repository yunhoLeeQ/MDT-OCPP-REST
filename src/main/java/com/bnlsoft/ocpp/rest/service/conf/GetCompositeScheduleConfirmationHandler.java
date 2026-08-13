package com.bnlsoft.ocpp.rest.service.conf;

import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.conf.GetCompositeScheduleConfirmation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetCompositeScheduleConfirmationHandler implements WebSocketInitiatedOcppConfHandler<GetCompositeScheduleConfirmation>
{
    @Override
    public Class<GetCompositeScheduleConfirmation> getPayloadType()
    {
        return GetCompositeScheduleConfirmation.class;
    }

    @Override
    public void handleMessage(ResultHandleInfo<GetCompositeScheduleConfirmation> info)
    {

    }
}

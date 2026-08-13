package com.bnlsoft.ocpp.rest.service.conf;

import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.conf.GetDiagnosticsConfirmation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetDiagnosticsConfirmationHandler implements WebSocketInitiatedOcppConfHandler<GetDiagnosticsConfirmation>
{
    @Override
    public Class<GetDiagnosticsConfirmation> getPayloadType()
    {
        return GetDiagnosticsConfirmation.class;
    }

    @Override
    public void handleMessage(ResultHandleInfo<GetDiagnosticsConfirmation> info)
    {

    }
}

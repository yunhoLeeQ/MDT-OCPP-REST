package com.bnlsoft.ocpp.rest.service.req;

import org.springframework.stereotype.Service;

import com.bnlsoft.ocpp.rest.service.ChargerInitiatedDataTransferService;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.ocpp.std.v16.req.DataTransferRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataTransferRequestHandler implements WebSocketInitiatedOcppReqHandler<DataTransferRequest>
{
    private final ChargerInitiatedDataTransferService service;

    @Override
    public Class<DataTransferRequest> getPayloadType()
    {
        return DataTransferRequest.class;
    }

    @Override
    public boolean isChargerMasterRequired(ReqHandleInfo<DataTransferRequest> info)
    {
        DataTransferRequest payload = info.getPayloadInstance();
        String messageId = payload.getMessageId();

        return "MeterValues".equals(messageId) || "unitprice.req".equals(messageId) || "statusnoti".equals(messageId)|| "chargingAlarm".equals(messageId);
    }

    @Override
    public void handleMessage(ReqHandleInfo<DataTransferRequest> info)
    {
        DataTransferRequest payload = info.getPayloadInstance();

        switch(payload.getMessageId())
        {
            case "MeterValues":
                info.addHandlerProgressInfo("dispatch to ", service.getClass().getCanonicalName() + ".meterValues");
                service.meterValues(info);
                break;
            case "unitprice.req":
                info.addHandlerProgressInfo("dispatch to ", service.getClass().getCanonicalName() + ".unitprice");
                service.unitprice(info);
                break;
            case "changemode.req":
                info.addHandlerProgressInfo("dispatch to ", service.getClass().getCanonicalName() + ".changemode");
                service.changemode(info);
                break;
            case "statusnoti":
                info.addHandlerProgressInfo("dispatch to ", service.getClass().getCanonicalName() + ".statusnoti");
                service.statusnoti(info);
                break;
            case "payment":
                info.addHandlerProgressInfo("dispatch to ", service.getClass().getCanonicalName() + ".payment");
                service.payment(info);
                break;
            case "appQRCodePayment.req":
                info.addHandlerProgressInfo("dispatch to ", service.getClass().getCanonicalName() + ".appQRCodePayment");
                service.appQRCodePayment(info);
                break;
            case "chargingAlarm":
                info.addHandleAdditionalInfo("dispatch to", service.getClass().getCanonicalName() + ".chargingAlarm");
                service.chargingAlarm(info);
                break;
            case "Authorize":
                info.addHandlerProgressInfo("dispatch to", service.getClass().getCanonicalName() + ".authorize");
                service.authorize(info);
                break;
            case "qrStatus.req":
                info.addHandlerProgressInfo("dispatch to", service.getClass().getCanonicalName() + ".qrStatus");
                service.qrStatus(info);
                break;
        }
    }
}
package com.bnlsoft.ocpp.rest.service;

import com.bnlsoft.ocpp.central.vo.type.*;
import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.ocpp.std.v16.req.DataTransferRequest;
import org.springframework.util.StringUtils;

public interface ChargerInitiatedDataTransferService {

    void meterValues(ReqHandleInfo<DataTransferRequest> info);

    void unitprice(ReqHandleInfo<DataTransferRequest> info);

    void changemode(ReqHandleInfo<DataTransferRequest> info);

    void statusnoti(ReqHandleInfo<DataTransferRequest> info);

    void payment(ReqHandleInfo<DataTransferRequest> info);

    void appQRCodePayment(ReqHandleInfo<DataTransferRequest> info);

    void chargingAlarm(ReqHandleInfo<DataTransferRequest> info);

    void authorize(ReqHandleInfo<DataTransferRequest> info);

    void qrStatus(ReqHandleInfo<DataTransferRequest> info);

    default DataTransferPayloadData getPayloadData(ReqHandleInfo<DataTransferRequest> info)
    {
        DataTransferRequest req = info.getPayloadInstance();
        if(!StringUtils.hasText(req.getMessageId()) || !StringUtils.hasText(req.getData()))
            return null;

        switch(req.getMessageId())
        {
            case "MeterValues":
                return ServerConfig.unpackPayload(req.getData(), DataTransferMeterValuesModel.class);
            case "unitpirce.req":
                return ServerConfig.unpackPayload(req.getData(), DataTransferUnitPriceModel.class);
            case "changemode.req":
                return ServerConfig.unpackPayload(req.getData(), DataTransferChangeModeModel.class);
            case "statusnoti":
                return ServerConfig.unpackPayload(req.getData(), DataTransferStatusNotiModel.class);
            case "payment":
                return ServerConfig.unpackPayload(req.getData(), DataTransferPaymentModel.class);
            case "appQRCodePayment.req":
                return ServerConfig.unpackPayload(req.getData(), DataTransferAppQRCodePaymentModel.class);
            case "chargingAlarm":
                return ServerConfig.unpackPayload(req.getData(), DataTransferChargingAlarmModel.class);
            case "Authorize":
                return ServerConfig.unpackPayload(req.getData(), DataTransferAuthorizeModel.class);
            case "qrStatus.req":
                return ServerConfig.unpackPayload(req.getData(), DataTransferQrStatusModel.class);

        }
        return null;
    }
}

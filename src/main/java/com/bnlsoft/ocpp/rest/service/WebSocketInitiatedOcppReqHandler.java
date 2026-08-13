package com.bnlsoft.ocpp.rest.service;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.OcppAction;

import java.util.Optional;

public interface WebSocketInitiatedOcppReqHandler<T extends OcppReqMessage>
{
    Class<T> getPayloadType();

    default boolean isChargerMasterRequired(ReqHandleInfo<T> info)
    {
        return false;
    }

    void handleMessage(ReqHandleInfo<T> info);

    default Optional<CsmsBoot> getRechgMaster(CsmsBootRepository csmsBootRepository, WSServerRequest req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId());
    }

    default OcppAction getOcppAction(WSServerRequest wsReq)
    {
        return OcppAction.simpleNameOf(wsReq.getActionSimpleName());
    }
}

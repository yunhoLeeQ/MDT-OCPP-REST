package com.bnlsoft.ocpp.rest.service.conf;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtStartHist;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtCntrlHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtStartHistRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.conf.RemoteStartTransactionConfirmation;
import com.ocpp.std.v16.type.ErrorCode;
import com.ocpp.std.v16.type.RemoteStartStopStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class RemoteStartTransactionConfirmationHandler implements WebSocketInitiatedOcppConfHandler<RemoteStartTransactionConfirmation>
{
    private final OperRmtStartHistRepository operRmtStartHistRepository;
    private final OperRmtCntrlHistRepository operRmtCntrlHistRepository;

    @Override
    public Class<RemoteStartTransactionConfirmation> getPayloadType()
    {
        return RemoteStartTransactionConfirmation.class;
    }

    @Override
    public boolean isChargerMasterRequired(ResultHandleInfo<RemoteStartTransactionConfirmation> info)
    {
        return true;
    }

    @Override
    public void handleMessage(ResultHandleInfo<RemoteStartTransactionConfirmation> info) {
        RemoteStartTransactionConfirmation payload = info.getPayloadInstance();

        operRmtCntrlHistRepository.findByKey_Uuid(info.getMsgId());

        OperRmtStartHist hist = operRmtStartHistRepository.findByUuid(info.getMsgId()).orElse(null);
        if(hist == null)
            info.addToCallError(ErrorCode.InternalError, "제어명령 실행 이력을 찾을 수 없습니다.", "uuid : " + info.getMsgId());

        if(hist != null) {
            hist.setRcptnStatus(payload.getStatus().name().toUpperCase());
            info.addHandlerProgressInfo("제어 실행 이력 수정[oper_rmt_start_hist]", hist);
            operRmtStartHistRepository.save(hist);
        
         
    }
}
}

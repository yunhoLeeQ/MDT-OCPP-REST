package com.bnlsoft.ocpp.rest.service.conf;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtCntrlHist;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtCntrlHistRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppConfHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.conf.ChangeAvailabilityConfirmation;
import com.ocpp.std.v16.type.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChangeAvailabilityConfirmationHandler implements WebSocketInitiatedOcppConfHandler<ChangeAvailabilityConfirmation>
{
    private final OperRmtCntrlHistRepository operRmtCntrlHistRepository;

    @Override
    public Class<ChangeAvailabilityConfirmation> getPayloadType()
    {
        return ChangeAvailabilityConfirmation.class;
    }

    @Override
    public boolean isChargerMasterRequired(ResultHandleInfo<ChangeAvailabilityConfirmation> info)
    {
        return true;
    }

    @Override
    public void handleMessage(ResultHandleInfo<ChangeAvailabilityConfirmation> info)
    {
        ChangeAvailabilityConfirmation payload = info.getPayloadInstance();
        OperRmtCntrlHist hist = operRmtCntrlHistRepository.findByKey_Uuid(info.getMsgId()).orElse(null);
        info.addHandlerProgressInfo("제어명령실행이력[oper_rmt_cntr_hist]", hist);
        if(hist == null)
            info.addToCallError(ErrorCode.InternalError, "제어명령 실행 이력을 찾을 수 없습니다.", "uuid : " + info.getMsgId());

        // 이력저장
        if(hist != null)
        {
            hist.setCntrlExcnDttm(ServerConfig.now());
            hist.setCntrlRslt(payload.getStatus());
            operRmtCntrlHistRepository.save(hist);
            info.addHandlerProgressInfo("이력 저장[oper_rmt_cntr_hist]", hist);
        }
    }
}

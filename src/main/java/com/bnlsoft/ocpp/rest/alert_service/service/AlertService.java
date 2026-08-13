package com.bnlsoft.ocpp.rest.alert_service.service;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbChargerOnlineStatus;
import com.bnlsoft.ocpp.rest.mog_database.dto.domain.OnlineStatus;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbChargerOnlineStatusRepository;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.service.sdk.ResultHandleInfo;
import com.ocpp.std.v16.req.DataTransferRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class AlertService {

    @Autowired
    private TbChargerOnlineStatusRepository tbChargerOnlineStatusRepository;

    public void updateChargerOnlineStatus(ReqHandleInfo<?> info) {
        try {

            String corpId = info.getMaster().getKey().getCorpID();
            String rechgstId = info.getMaster().getKey().getRechgstID();
            String rechgrId = info.getMaster().getKey().getRechgrID();
            String action = info.getOcppAction().name();

            if(action.equals("ChargePointDataTransfer")){
                DataTransferRequest payload = (DataTransferRequest) info.getPayloadInstance();
                action = "DataTransfer(" + payload.getMessageId() + ")";
            }

            // 충전기 온라인 상태 조회 및 업데이트 (UPSERT)
            TbChargerOnlineStatus status = tbChargerOnlineStatusRepository
                    .findByCorpIdAndRechgstIdAndRechgrId(corpId, rechgstId, rechgrId)
                    .orElseGet(() -> {
                        TbChargerOnlineStatus entity = new TbChargerOnlineStatus();
                        entity.setCorpId(corpId);
                        entity.setRechgstId(rechgstId);
                        entity.setRechgrId(rechgrId);
                        return entity;
                    });

            // 현재 시간 (lastOcpcReceivedAt)
            LocalDateTime now = LocalDateTime.now();

            status.setLastAction(action);
            status.setLastReceivedAt(now);
            status.setIsOnline(OnlineStatus.ONLINE);

            tbChargerOnlineStatusRepository.save(status);
            // 로그 적제
//            info.addHandlerProgressInfo("온라인 상태 갱신[tb_charger_online_status]", status);
        }catch (Exception e) {
            log.error(e.getMessage());
//            info.addHandlerProgressInfo("온라인 상태 갱신 실패[tb_charger_online_status]", e.getMessage());
        }
    }

    public void updateChargerOnlineStatus(ResultHandleInfo<?> info) {
        try {

            String corpId = info.getMaster().getKey().getCorpID();
            String rechgstId = info.getMaster().getKey().getRechgstID();
            String rechgrId = info.getMaster().getKey().getRechgrID();
            String action = info.getOcppAction().name();

            if(action.equals("ChargePointDataTransfer")){
                DataTransferRequest payload = (DataTransferRequest) info.getPayloadInstance();
                action = "DataTransfer(" + payload.getMessageId() + ")";
            }

            // 충전기 온라인 상태 조회 및 업데이트 (UPSERT)
            TbChargerOnlineStatus status = tbChargerOnlineStatusRepository
                    .findByCorpIdAndRechgstIdAndRechgrId(corpId, rechgstId, rechgrId)
                    .orElseGet(() -> {
                        TbChargerOnlineStatus entity = new TbChargerOnlineStatus();
                        entity.setCorpId(corpId);
                        entity.setRechgstId(rechgstId);
                        entity.setRechgrId(rechgrId);
                        return entity;
                    });

            // 현재 시간 (lastOcpcReceivedAt)
            LocalDateTime now = LocalDateTime.now();

            status.setLastAction(action);
            status.setLastReceivedAt(now);
            status.setIsOnline(OnlineStatus.ONLINE);

            tbChargerOnlineStatusRepository.save(status);
            // 로그 적제
//            info.addHandlerProgressInfo("온라인 상태 갱신[tb_charger_online_status]", status);
        }catch (Exception e) {
            log.error(e.getMessage());
//            info.addHandlerProgressInfo("온라인 상태 갱신 실패[tb_charger_online_status]", e.getMessage());
        }
    }
}

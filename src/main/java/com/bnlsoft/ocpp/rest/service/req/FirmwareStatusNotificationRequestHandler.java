package com.bnlsoft.ocpp.rest.service.req;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperFmwUpdHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatus;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatusHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatusHist.Key;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperFmwUpdHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.FirmwareStatusNotificationConfirmation;
import com.ocpp.std.v16.req.FirmwareStatusNotificationRequest;
import com.ocpp.std.v16.type.FirmwareStatus;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class FirmwareStatusNotificationRequestHandler implements WebSocketInitiatedOcppReqHandler<FirmwareStatusNotificationRequest>
{
    private final OperRechgrStatusRepository operRechgrStatusRepository;
    private final OperRechgrStatusHistRepository operRechgrStatusHistRepository;
    private final OperFmwUpdHistRepository operFmwUpdHistRepository;

    @Override
    public Class<FirmwareStatusNotificationRequest> getPayloadType()
    {
        return FirmwareStatusNotificationRequest.class;
    }

    @Override
    public boolean isChargerMasterRequired(ReqHandleInfo<FirmwareStatusNotificationRequest> info)
    {
        return true;
    }

    @Override
    public void handleMessage(ReqHandleInfo<FirmwareStatusNotificationRequest> info)
    {
        // 충전기 마스터 조회
        CsmsBoot master = info.getMaster();
        FirmwareStatusNotificationRequest payload = info.getPayloadInstance();

        //최근 운영충전기상태 조회(connectorId는 1로 하드코딩됨 현재 모든충전기 1번커넥터밖에 존재하지 않음.)
        OperRechgrStatus latest = operRechgrStatusRepository.findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrIdAndKey_CnnctrIdOrderByRegDttmDesc(
                        master.getKey().getCorpID()
                        ,master.getKey().getRechgstID()
                        ,master.getKey().getRechgrID()
                        ,"1"
                )
                .orElse(null);
        log.info("최근 이력[oper_rechgr_status] : " + (latest ==  null ? "null" : ServerConfig.packPayload(latest)));

        //최근 업데이트펌웨어이력 조회
        OperFmwUpdHist latestFmwUpdHist = operFmwUpdHistRepository.findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDOrderByRegDttmDesc(
                         master.getKey().getCorpID()
                        ,master.getKey().getRechgstID()
                        ,master.getKey().getRechgrID()
                )
                .orElse(null);
        log.info("최근 이력[oper_fmw_upt_hist] : " + (latestFmwUpdHist ==  null ? "null" : ServerConfig.packPayload(latestFmwUpdHist)));
        OperFmwUpdHist.Key OperfmuUpdkey = Optional.ofNullable(latestFmwUpdHist).map(OperFmwUpdHist::getKey).orElse(null);
        
        
        OperRechgrStatus rechgrStatus = new OperRechgrStatus();
        OperRechgrStatus.Key key = Optional.ofNullable(latest).map(OperRechgrStatus::getKey).orElse(null);
        rechgrStatus.setKey(key);
        rechgrStatus.setCrtModeCd(Optional.ofNullable(latest).map(OperRechgrStatus::getCrtModeCd).orElse(null));
        rechgrStatus.setRechgStatusCd(Optional.ofNullable(latest).map(OperRechgrStatus::getRechgStatusCd).orElse(null));
        
        //펌웨어 버전 가져오는 부분(최근 업데이트펌웨어이력 조회 후 저장)
        String fmwStatusCd = Optional.ofNullable(payload.getStatus()).map(e -> e.name().toUpperCase() ).orElse(null);
        String fmwStatusInstalled = Optional.ofNullable(FirmwareStatus.Installed).map(e -> e.name().toUpperCase() ).orElse(null);
        boolean isSamefmwStatusCd = fmwStatusCd.equals(fmwStatusInstalled); 
        if(!isSamefmwStatusCd) //펌웨어진행상태가 Installed가 아니면 기존이력의 버전 적재
            rechgrStatus.setFmwVer(Optional.ofNullable(latest).map(OperRechgrStatus::getFmwVer).orElse(null));
        if(isSamefmwStatusCd)  //펌웨어진행상태가 Installed가 맞으면 최근업데이트펌웨어이력의 버전 적재
            rechgrStatus.setFmwVer(OperfmuUpdkey.getFmwVer());
        //펌웨어상태이력 oper_rechgr_status 테이블에 업데이트
        rechgrStatus.setFmwStatusCd(Optional.ofNullable(payload.getStatus()).map(e -> e.name().toUpperCase() ).orElse(null));
        rechgrStatus.setRegUserNo(Optional.ofNullable(latest).map(OperRechgrStatus::getRegUserNo).orElse(""));
        rechgrStatus.setPrcsUserNo(Optional.ofNullable(latest).map(OperRechgrStatus::getPrcsUserNo).orElse(""));
        rechgrStatus.setPrcsDttm(ServerConfig.now());
        info.addHandlerProgressInfo("이력 저장[oper_rechgr_status]", rechgrStatus);
        operRechgrStatusRepository.save(rechgrStatus);
        
        // 운영충전기상태이력 저장
        OperRechgrStatusHist rechgrStatusHist = new OperRechgrStatusHist();
        OperRechgrStatusHist.Key histKey = Key.builder()
        .rcptnDttm(ServerConfig.now())
        .corpId(key.getCorpId())
        .rechgstId(key.getRechgstId())
        .rechgrId(key.getRechgrId())
        .cnnctrId(key.getCnnctrId())
        .build();
        rechgrStatusHist.setKey(histKey);
        rechgrStatusHist.setRechgStatusCd(Optional.ofNullable(latest).map(OperRechgrStatus::getRechgStatusCd).orElse(""));
        //펌웨어 버전 가져오는 부분(최근 업데이트펌웨어이력 조회 후 저장)
        if(!isSamefmwStatusCd) //펌웨어진행상태가 Installed가 아니면 기존이력의 버전 적재
            rechgrStatusHist.setFmwVer(Optional.ofNullable(latest).map(OperRechgrStatus::getFmwVer).orElse(null));
        if(isSamefmwStatusCd)  //펌웨어진행상태가 Installed가 맞으면 최근업데이트펌웨어이력의 버전 적재
            rechgrStatusHist.setFmwVer(OperfmuUpdkey.getFmwVer());
        rechgrStatusHist.setFmwStatusCd(Optional.ofNullable(payload.getStatus()).map(e -> e.name().toUpperCase() ).orElse(null));
        rechgrStatusHist.setRegUserNo(Optional.ofNullable(latest).map(OperRechgrStatus::getRegUserNo).orElse(""));
        rechgrStatusHist.setRegDttm(ServerConfig.now());
        rechgrStatusHist.setPrcsUserNo(Optional.ofNullable(latest).map(OperRechgrStatus::getPrcsUserNo).orElse(""));
        rechgrStatusHist.setPrcsDttm(ServerConfig.now());
        info.addHandlerProgressInfo("이력 저장[oper_rechgr_status_hist]", rechgrStatusHist);       
        operRechgrStatusHistRepository.save(rechgrStatusHist);
            
        
        // 웹소켓으로 전송할 메세지 추가
        FirmwareStatusNotificationConfirmation conf = new FirmwareStatusNotificationConfirmation();
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }
}

package com.bnlsoft.ocpp.rest.service.req;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import com.bnlsoft.ocpp.rest.alert_service.service.AlertService;
import com.bnlsoft.ocpp.rest.me_rest_api.dto.MeChargerStatusDto;
import com.bnlsoft.ocpp.rest.me_rest_api.service.MeRestApiClient;
import com.bnlsoft.ocpp.rest.mog_database.dto.ChargeStation;
import com.bnlsoft.ocpp.rest.mog_database.repository.ChargeStationRepository;
import org.springframework.stereotype.Service;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.mog_database.dto.HChargerInfo;
import com.bnlsoft.ocpp.rest.mog_database.dto.TbCarStatus;
import com.bnlsoft.ocpp.rest.mog_database.repository.HChargerInfoRepository;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbCarStatusRepository;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperBrrHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatus;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatusHist;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperBrrHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.req.common.HandlerUtility;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.StatusNotificationConfirmation;
import com.ocpp.std.v16.req.StatusNotificationRequest;
import com.ocpp.std.v16.type.ChargePointErrorCode;
import com.ocpp.std.v16.type.ChargePointStatus;
import com.ocpp.std.v16.type.UserType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatusNotificationRequestHandler implements WebSocketInitiatedOcppReqHandler<StatusNotificationRequest> {
    private final OperBrrHistRepository operBrrHistRepository;
    private final OperRechgrStatusRepository operRechgrStatusRepository;
    private final OperRechgrStatusHistRepository operRechgrStatusHistRepository;
    private final OperRechgHistRepository rechgHistRepository;
    private final TbCarStatusRepository tbCarStatusRepository;
    private final HChargerInfoRepository hChargerInfoRepository;
    private final HandlerUtility handlerUtility;
    private final MeRestApiClient meRestApiClient;
    private final ChargeStationRepository chargeStationRepository;
    private final AlertService alertService;

    private String getTimeStamp(ZonedDateTime time) {
        if (time == null)
            return "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return time.format(formatter);
    }

    @Override
    public Class<StatusNotificationRequest> getPayloadType() {
        return StatusNotificationRequest.class;
    }

    @Override
    public boolean isChargerMasterRequired(ReqHandleInfo<StatusNotificationRequest> info) {
        return true;
    }

    private UserType getUserType(String idTag) {
        return UserType.idTagOf(idTag.substring(0, 1));
    }

    private String getCertCont(String idTag) {
        return idTag.substring(1);
    }

    private String getStatusCode(ChargePointStatus status) {
        switch (status) {
            case Faulted:
            case SuspendedEV:
            case SuspendedEVSE:
                return "1"; // return 통신이상
            case Available:
            case Preparing:
            case Finishing:
                return "2"; // return 충전대기
            case Charging:
                return "3"; // return 충전중
            case Unavailable:
            case Pause:
                return "4"; // return 운영중지
            case Maintenance:
                return "5"; // return 점검중
            case Reserved:
                return "6"; // return 예약중
            default:
                return "0"; // return 알수없음
        }
    }
    private String getCarStatus(ChargePointStatus status){
        switch (status) {
            case Preparing:
                return "도킹성공";
            case Charging:
                return "충전중";
            case Finishing:
                return "충전완료";
            //case Unavailable:
            // case Pause:
            //     return "4"; // return 운영중지
            // case Maintenance:
            //     return "5"; // return 점검중
            // case Reserved:
            //     return "6"; // return 예약중
            // default:
                //return "0"; // return 알수없음
            default:
                return "";
        }
    }

    @Override
    public void handleMessage(ReqHandleInfo<StatusNotificationRequest> info) {

        // 충전기 마스터 조회
        CsmsBoot master = info.getMaster();
        StatusNotificationRequest payload = info.getPayloadInstance();

        // 최근운영장애이력 조회
        OperBrrHist latestHist = operBrrHistRepository
                .findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDOrderByRegDttmDesc(
                        master.getKey().getCorpID(), master.getKey().getRechgstID(), master.getKey().getRechgrID(),
                        "" + payload.getConnectorId())
                .orElse(null);
        info.addHandlerProgressInfo("최근 이력[oper_brr_hist]", latestHist);

        // 최근 운영충전기상태 조회
        OperRechgrStatus latest = operRechgrStatusRepository
                .findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrIdAndKey_CnnctrIdOrderByRegDttmDesc(
                        master.getKey().getCorpID(), master.getKey().getRechgstID(), master.getKey().getRechgrID(),
                        "" + payload.getConnectorId())
                .orElse(null);
        info.addHandlerProgressInfo("최근 이력[oper_rechgr_status] : ", latest);

        // 운영장애이력 저장시(기존 NoError가 아닐경우 )
        if (payload.getErrorCode() != ChargePointErrorCode.NoError) {
            OperBrrHist brrHist = new OperBrrHist(payload, master);

            String lastVBrrCD = Optional.ofNullable(latestHist).map(OperBrrHist::getVendorBrrCd).orElse("");
            String currentVBrrCD = payload.getVendorErrorCode();
            String lastRechgStatusCD = Optional.ofNullable(latest).map(OperRechgrStatus::getRechgStatusCd).orElse("");
            String currentRechgStatusCD = Optional.ofNullable(payload.getStatus()).map(e -> e.name().toUpperCase())
                    .orElse("");
            boolean isSameVBrrCd = lastVBrrCD.equals(currentVBrrCD);
            boolean isSameRechgStatusCd = lastRechgStatusCD.equals(currentRechgStatusCD);
            boolean isActn = "Y".equals(Optional.ofNullable(latestHist).map(OperBrrHist::getActnYn).orElse(""));
            // 운영장애이력의 UUID 적재
            brrHist.setUuid(info.getMsgId());

            // VENDOR_ER_CD 가 동일하고, ACTN_YN 가 Y이면 적재, N이면 적재 X, RECHG_STATUS_CD가 동일하다면 적재 X
            if (isSameVBrrCd && !isActn && isSameRechgStatusCd)
                brrHist = null;

            if (brrHist != null) {
                info.addHandlerProgressInfo("이력 저장[oper_brr_hist]", brrHist);
                operBrrHistRepository.save(brrHist);
            }
        }

        // 운영충전기상태 저장
        OperRechgrStatus operRechgrStatus = operRechgrStatusRepository.findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrIdAndKey_CnnctrIdOrderByRegDttmDesc(master.getKey().getCorpID(), master.getKey().getRechgstID(), master.getKey().getRechgrID(), payload.getConnectorId().toString()).orElse(null);
        if(operRechgrStatus != null){
            operRechgrStatus.setPrcsDttm(ServerConfig.now());
            operRechgrStatus.setRechgStatusCd(Optional.ofNullable(payload.getStatus()).map(e -> e.name().toUpperCase() ).orElse(null));
            operRechgrStatusRepository.save(operRechgrStatus);
            info.addHandlerProgressInfo("이력 저장[oper_rechgr_status]", operRechgrStatus);
        }else{
            OperRechgrStatus rechgrStatus = new OperRechgrStatus(payload, master);
            info.addHandlerProgressInfo("이력 저장[oper_rechgr_status]", rechgrStatus);
            rechgrStatus.setFmwVer(Optional.ofNullable(latest).map(OperRechgrStatus::getFmwVer).orElse("")); // 펌웨어버전
            rechgrStatus.setFmwStatusCd(Optional.ofNullable(latest).map(OperRechgrStatus::getFmwStatusCd).orElse("")); // 펌웨어상태코드
            operRechgrStatusRepository.save(rechgrStatus);
        }
        

        //h_charger_info 이력 저장
        HChargerInfo infoStatus = new HChargerInfo();
        infoStatus.setChargerId(Integer.parseInt(master.getKey().getRechgrID())); // 충전기아이디
//        infoStatus.setChargerMode(Optional.ofNullable(payload.getStatus()).map(e -> e.name().toUpperCase() ).orElse(null)); // 충전기모드
        infoStatus.setChargerMode("0001"); // 충전기모드
        infoStatus.setChargerStatus(Optional.ofNullable(payload.getStatus()).map(e -> e.name().toUpperCase() ).orElse(null)); // 충전기 상태
        infoStatus.setChargerType(handlerUtility.getChargetType()); // 충전기타입
        infoStatus.setChargerWattage(0); // 충전전력량 - 확인필요
        infoStatus.setCreatedAt(ServerConfig.now()); // 생성시간
        infoStatus.setIns(payload.getStatus().getState()); // ins - 확인필요(해당 부분으로 상태조회에 대기중, 충전중 표시중 데이터 필요함, 충전기 상태값으로 넣으면 될듯함// )
        infoStatus.setStationCode(master.getKey().getRechgstID()); // 충전소코드
        infoStatus.setOutletId(payload.getConnectorId()); // 충전건아이디
        infoStatus.setUpdatedAt(ServerConfig.now()); // 수정시간
        info.addHandlerProgressInfo("이력 저장[h_charger_info]", infoStatus);
        hChargerInfoRepository.save(infoStatus);


        // 운영충전기상태이력 저장
        OperRechgrStatusHist rechgrStatusHist = new OperRechgrStatusHist(payload, master);
        info.addHandlerProgressInfo("이력 저장[oper_rechgr_status_hist]", rechgrStatusHist);
        rechgrStatusHist.setFmwVer(Optional.ofNullable(latest).map(OperRechgrStatus::getFmwVer).orElse("")); // 펌웨어버전
        rechgrStatusHist.setFmwStatusCd(Optional.ofNullable(latest).map(OperRechgrStatus::getFmwStatusCd).orElse("")); // 펌웨어상태코드
        rechgrStatusHist.setUuid(info.getMsgId());
        operRechgrStatusHistRepository.save(rechgrStatusHist);

        TbCarStatus tbCarStatus = tbCarStatusRepository.findByChargeBoxIdAndChargePointIdAndConnectorId(master.getKey().getRechgstID(), master.getKey().getRechgrID(),"" + payload.getConnectorId()).orElse(null);
        
        if(tbCarStatus != null && !getCarStatus(payload.getStatus()).equals("")){
            
            tbCarStatus.setCarStatus(getCarStatus(payload.getStatus()));
            tbCarStatusRepository.save(tbCarStatus);
            
        }

        //환경부 충전기 상태 전송
        ChargeStation chargeStation = chargeStationRepository.findByStationId(master.getKey().getRechgstID()).orElse(null);
        if(chargeStation != null && chargeStation.getEmSID() != null && !chargeStation.getEmSID().isBlank()){
            MeChargerStatusDto meChargerStatusDto = new MeChargerStatusDto();
            meChargerStatusDto.setSid(chargeStation.getEmSID());
            meChargerStatusDto.setCid(master.getKey().getRechgrID());
            meChargerStatusDto.setStatus(getStatusCode(payload.getStatus()));
            try{
                info.addHandleAdditionalInfo("환경부 충전상태 API 전송결과 : ", meRestApiClient.sendStatus(meChargerStatusDto));
            }
            catch(Exception e){
                info.addHandleAdditionalInfo("환경부 충전기 상태 API 전송실패 : ", e.toString());
            }

        }




        // 웹소켓으로 전송할 메세지 추가
        StatusNotificationConfirmation conf = new StatusNotificationConfirmation();
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }
}

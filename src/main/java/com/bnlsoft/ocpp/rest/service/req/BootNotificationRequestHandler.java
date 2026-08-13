package com.bnlsoft.ocpp.rest.service.req;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.bnlsoft.ocpp.rest.mog_database.dto.Charger;
import com.bnlsoft.ocpp.rest.mog_database.repository.ChargerRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbCar;
import com.bnlsoft.ocpp.rest.mog_database.dto.TbRfidCard;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbCarRepository;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbRfidCardRepository;
import com.bnlsoft.ocpp.rest.ms_database.dto.BootTR;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatus;
import com.bnlsoft.ocpp.rest.ms_database.repository.BootTRRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsCertRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.req.common.HandlerUtility;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.BootNotificationConfirmation;
import com.ocpp.std.v16.req.BootNotificationRequest;
import com.ocpp.std.v16.req.ChangeConfigurationRequest;
import com.ocpp.std.v16.req.SendLocalListRequest;
import com.ocpp.std.v16.type.AuthorizationData;
import com.ocpp.std.v16.type.AuthorizationStatus;
import com.ocpp.std.v16.type.IdTagInfo;
import com.ocpp.std.v16.type.LocalListUpdateType;
import com.ocpp.std.v16.type.OcppAction;
import com.ocpp.std.v16.type.UserType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class BootNotificationRequestHandler implements WebSocketInitiatedOcppReqHandler<BootNotificationRequest> {
    private final CsmsCertRepository csmsCertRepository;
    private final BootTRRepository bootTRRepository;
    private final HandlerUtility handlerUtility;
    private final OperRechgrStatusRepository operRechgrStatusRepository;
    private final TbRfidCardRepository tRfidCardRepository;
    private final TbCarRepository tbCarRepository;
    private final ChargerRepository chargerRepository;

    @Override
    public Class<BootNotificationRequest> getPayloadType() {
        return BootNotificationRequest.class;
    }

    @Override
    public boolean isChargerMasterRequired(ReqHandleInfo<BootNotificationRequest> info) {
        return true;
    }

    @Override
    public void handleMessage(ReqHandleInfo<BootNotificationRequest> info) {
        // 충전기 마스터 조회
        CsmsBoot master = info.getMaster();

        // 이력 저장
        BootTR tr = Optional.ofNullable(master)
                .map(CsmsBoot::toBootTR)
                .orElse(BootTR.reject(info.getWsReq(), info.getReqBody(), new CsmsBoot()));

        Optional.ofNullable(tr).ifPresent(b -> info.addHandlerProgressInfo("이력 저장[TB_BOOT_TR]", b));
        Optional.ofNullable(tr).ifPresent(bootTRRepository::save);

        BootNotificationRequest payload = info.getPayloadInstance();
        syncChargerInfo(info, master, payload);


        // websocket 응답
        BootNotificationConfirmation conf = Optional.ofNullable(master).map(CsmsBoot::toResponse)
                .orElse(new CsmsBoot().rejectedToResponse());
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());

        try {
            // 서버가 다운되면서 기존 Certify_Key 가 휘발된 경우 Boot 시 해당 트랜잭션키 Insert
            List<OperRechgrStatus> operRechgrStatusList = operRechgrStatusRepository
                    .findByKey_RechgstIdAndKey_RechgrId(info.getRechgstId(), info.getRechgrId());
            for (OperRechgrStatus rechgrStatus : operRechgrStatusList) {
                handlerUtility.setChargeType(master.getKey().getRechgrID(), master.getKey().getRechgstID());
                if (rechgrStatus.getRechgStatusCd().equals("CHARGING")) {
                    String uniqDicKey = master.getKey().getRechgstID() + master.getKey().getRechgrID()
                            + rechgrStatus.getKey().getCnnctrId();
                    if (!handlerUtility.getCertKeyDictionary().containsKey(uniqDicKey)) {
                        handlerUtility.getCertKeyDictionary().put(uniqDicKey, rechgrStatus.getCertKey());
                    }
                }
            }
        } catch (Exception e) {
            info.addHandlerProgressInfo("boot_certifyKey_Error", e.toString());
        }

        if (master != null) {
            // 선결제금액설정
            ChangeConfigurationRequest changeConfigurationRequestFullRechgAmt = new ChangeConfigurationRequest();
            changeConfigurationRequestFullRechgAmt.setKey("FullRechgAmt");
            changeConfigurationRequestFullRechgAmt.setValue(master.getFullRechgAmt().toString());

            info.addToCall(
                    WebSocketRestRequest.builder()
                            .msgId(UUID.randomUUID().toString())
                            .action(OcppAction.ChangeConfiguration)
                            .rechgstId(info.getRechgstId())
                            .rechgrId(info.getRechgrId())
                            .payload(changeConfigurationRequestFullRechgAmt)
                            .build());
        }
        // // 개인이용제한여부
        // ChangeConfigurationRequest changeConfigurationRequestPersonUtztnLmtYn = new
        // ChangeConfigurationRequest();
        // changeConfigurationRequestPersonUtztnLmtYn.setKey("PersonUtztnLmtYn");
        // changeConfigurationRequestPersonUtztnLmtYn.setValue(master.getPersonUtztnLmtYn());
        //
        // info.addToCall(
        // WebSocketRestRequest.builder()
        // .msgId(UUID.randomUUID().toString())
        // .action(OcppAction.ChangeConfiguration)
        // .rechgstId(info.getRechgstId())
        // .rechgrId(info.getRechgrId())
        // .payload(changeConfigurationRequestPersonUtztnLmtYn)
        // .build()
        // );
        //
        // // 개인이용제한시간
        // ChangeConfigurationRequest changeConfigurationRequestPersonUtztnLmtHr = new
        // ChangeConfigurationRequest();
        // changeConfigurationRequestPersonUtztnLmtHr.setKey("PersonUtztnLmtHr");
        // changeConfigurationRequestPersonUtztnLmtHr.setValue(master.getPersonUtztnLmtHr());
        //
        // info.addToCall(
        // WebSocketRestRequest.builder()
        // .msgId(UUID.randomUUID().toString())
        // .action(OcppAction.ChangeConfiguration)
        // .rechgstId(info.getRechgstId())
        // .rechgrId(info.getRechgrId())
        // .payload(changeConfigurationRequestPersonUtztnLmtHr)
        // .build()
        // );
        // }
        //

        // 법인 카드 인증 리스트 목록 전송
        if (master != null) {
            SendLocalListRequest sendLocalListRequest = new SendLocalListRequest();
            sendLocalListRequest.setUpdateType(LocalListUpdateType.Full);
            sendLocalListRequest.setListVersion(csmsCertRepository.getCertSeq(master.getKey().getCorpID(),
                    info.getRechgstId(), info.getRechgrId()));
            sendLocalListRequest.setLocalAuthorizationList(new ArrayList<>());

            List<TbRfidCard> tbRfidCardList = tRfidCardRepository.findBySid(master.getKey().getRechgstID());
            if (!tbRfidCardList.isEmpty()) { // 카드리스트가 빈 리스트가 아니면
                for (TbRfidCard tbRfidCard : tbRfidCardList) {
                    TbCar tbCar = null;
                    String carNumber = UserType.C.toString() + tbRfidCard.getRfidNumber(); // 차량번호가 없을때는 idTag를
                                                                                           // parentIdtag에 넣어준다.
                    if (tbRfidCard != null) {
                        tbCar = tbCarRepository.findByRfidIdx(tbRfidCard.getRfidIdx()).orElse(null);
                    }
                    if (tbCar != null) {
                        carNumber = tbCar.getCarNumber();
                    }
                    AuthorizationData ad = AuthorizationData.builder()
                            .idTag(UserType.C.toString() + tbRfidCard.getRfidNumber())
                            .idTagInfo(new IdTagInfo(null, carNumber, AuthorizationStatus.Accepted))
                            .build();
                    sendLocalListRequest.getLocalAuthorizationList().add(ad);
                }
                // 오프라인 로컬인증 기능 상태 true 로 전환
                ChangeConfigurationRequest localAuthorizeOffline = new ChangeConfigurationRequest();
                localAuthorizeOffline.setKey("LocalAuthorizeOffline");
                localAuthorizeOffline.setValue("true");

                info.addToCall(
                        WebSocketRestRequest.builder()
                                .msgId(UUID.randomUUID().toString())
                                .action(OcppAction.ChangeConfiguration)
                                .rechgstId(info.getRechgstId())
                                .rechgrId(info.getRechgrId())
                                .payload(localAuthorizeOffline)
                                .build());

                info.addToCall(
                        WebSocketRestRequest.builder()
                                .msgId(UUID.randomUUID().toString())
                                .action(OcppAction.SendLocalList)
                                .rechgstId(info.getRechgstId())
                                .rechgrId(info.getRechgrId())
                                .payload(sendLocalListRequest)
                                .build());
            }
        }

    }

    void syncChargerInfo(ReqHandleInfo<BootNotificationRequest> info,
                         CsmsBoot master,
                         BootNotificationRequest payload) {
        if (master == null || payload == null) {
            return;
        }

        String firmwareVersion = normalizeOptionalValue(payload.getFirmwareVersion());
        String iccid = normalizeOptionalValue(payload.getIccid());
        if (firmwareVersion == null && iccid == null) {
            return;
        }

        try {
            String stationCode = master.getKey().getRechgstID();
            int chargerId = Integer.parseInt(master.getKey().getRechgrID());
            List<Charger> chargers = chargerRepository
                    .findAllByStationCodeAndChargerId(stationCode, chargerId);
            if (chargers == null || chargers.isEmpty()) {
                log.warn("BootNotification charger update target not found: stationCode={}, chargerId={}",
                        stationCode, chargerId);
                info.addHandlerProgressInfo("충전기 정보[CHARGER] 업데이트 대상 없음",
                        "stationCode=" + stationCode + ", chargerId=" + chargerId);
                return;
            }

            List<Charger> changedChargers = new ArrayList<>();
            for (Charger charger : chargers) {
                boolean changed = false;
                if (firmwareVersion != null
                        && !Objects.equals(firmwareVersion, charger.getSoftwareVersion())) {
                    charger.setSoftwareVersion(firmwareVersion);
                    changed = true;
                }
                if (iccid != null && !Objects.equals(iccid, charger.getLteNum())) {
                    charger.setLteNum(iccid);
                    changed = true;
                }
                if (changed) {
                    changedChargers.add(charger);
                }
            }

            if (!changedChargers.isEmpty()) {
                chargerRepository.saveAll(changedChargers);
                String progress = "변경 행 수: " + changedChargers.size();
                if (iccid != null) {
                    progress += ", ICCID: " + maskIccid(iccid);
                }
                info.addHandlerProgressInfo("충전기 정보[CHARGER] 업데이트", progress);
            }
        } catch (Exception ex) {
            log.error("BootNotificationRequestHandler - charger information update failed: {}",
                    ex.getClass().getSimpleName());
            info.addHandlerProgressInfo("충전기 정보[CHARGER] 업데이트 실패",
                    ex.getClass().getSimpleName());
        }
    }

    private String normalizeOptionalValue(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private String maskIccid(String iccid) {
        int visibleLength = Math.min(4, iccid.length());
        return "****" + iccid.substring(iccid.length() - visibleLength);
    }
}

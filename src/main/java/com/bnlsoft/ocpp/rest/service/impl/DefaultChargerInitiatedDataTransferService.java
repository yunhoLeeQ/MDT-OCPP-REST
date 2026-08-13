package com.bnlsoft.ocpp.rest.service.impl;

import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.bnlsoft.ocpp.central.vo.type.*;
import com.bnlsoft.ocpp.rest.alert_service.service.AlertService;
import com.bnlsoft.ocpp.rest.ms_database.dto.*;
import com.bnlsoft.ocpp.rest.ms_database.repository.*;
import com.bnlsoft.ocpp.rest.mog_database.dto.*;
import com.bnlsoft.ocpp.rest.mog_database.repository.*;
import com.bnlsoft.ocpp.rest.service.NuroService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.mog_database.dto.domain.BusinessId;
import com.bnlsoft.ocpp.rest.ms_database.DateConverter;
import com.bnlsoft.ocpp.rest.ms_database.StatusModRegService;
import com.bnlsoft.ocpp.rest.service.ChargerInitiatedDataTransferService;
import com.bnlsoft.ocpp.rest.service.TransactionIdManager;
import com.bnlsoft.ocpp.rest.service.req.common.HandlerUtility;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.DataTransferConfirmation;
import com.ocpp.std.v16.req.DataTransferRequest;
import com.ocpp.std.v16.type.DataTransferStatus;
import com.ocpp.std.v16.type.UserType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultChargerInitiatedDataTransferService implements ChargerInitiatedDataTransferService
{
    private final CsmsCertRepository csmsCertRepository;
    private final CsmsUpcRepository csmsUpcRepository;
    private final OperRechgngHistRepository operRechgngHistRepository;
    private final OperRechgHistRepository operRechgHistRepository;
    private final DTUnitpriceTRRepository dtUnitpriceTRRepository;
    private final OperRechgrStatusRepository operRechgrStatusRepository;
    private final OperRechgModeHistRepository operRechgModeHistRepository;
    private final OperStlmHistRepository operStlmHistRepository;
    private final StatusModRegService statusModRegService;
    private final TransactionIdManager transactionIdManager;
    private final StarttrTRRepository starttrTRRepository;
    private final OperRmtStartHistRepository operRmtStartHistRepository;
    private final HChargeInprogressRepository hChargeInprogressRepository;
    private final HandlerUtility handlerUtility;
    private final HPaymentRepository hPaymentRepository;
    private final ChargerRepository chargerRepository;
    private final TbUserAuthRepository tbUserAuthRepository;
    private final TbRoamingDateRepository tbroamingDateRepository;
    private final TbRoamingPriceRepository tbroamingPriceRepository;
    private final ChargeStationRepository chargeStationRepository;
    private final TbUnitPriceRepository tbUnitPriceRepository;
    private final TbUnitPriceDetailRepository tbUnitPriceDetailRepository;
    private final UnitPriceRepository unitPriceRepository;
    private final UnitPriceDetailRepository unitPriceDetailRepository;
    private final HCertifyRepository hCertifyRepository;
    private final AlertService alertService;
    private final TbUsersRepository tbUsersRepository;
    private final TbMembershipCardRepository tbMembershipCardRepository;
    private final NuroService nuroService;

    @Value("${server.port}")
    private int port;

    private DateConverter dateConverter;
    private UserType getUserType(String idTag)
    {
        return UserType.idTagOf(idTag);
    }

    private String getCertCont(String idTag)
    {
        return idTag.substring(1);
    }

    String getUserNoByIdtag(String idTag, CsmsBoot master) {
        if(!StringUtils.hasText(idTag))
            return null;
        String userNo = null;
        OperRmtStartHist rmtHist = null;
        UserType userType = UserType.idTagOf(idTag);
        String certCont = idTag.substring(1);
        if(userType == UserType.C)
            userNo = csmsCertRepository.findByUserTypeCdAndCertCont(userType, certCont)
                .map(cert -> cert.getKey().getUserNo())
                .orElse(null);
        if(userType == UserType.M)
        {
            rmtHist = operRmtStartHistRepository.findFirstByKey_RechgstIdAndKey_RechgrIdOrderByTrnIdDesc(master.getKey().getRechgstID(), master.getKey().getRechgrID()).orElse(null);
            userNo = rmtHist.getKey().getRegUserNo();
        }
                    
        return userNo;
    }
    
    @Override
    public void meterValues(ReqHandleInfo<DataTransferRequest> info) {

        // 충전기 마스터
        CsmsBoot master = info.getMaster();

        //info.addHandlerProgressInfo("단가마스터[v_csms_boot]", upc);
        // data 파싱
        DataTransferMeterValuesModel data = (DataTransferMeterValuesModel) getPayloadData(info);
        info.addHandlerProgressInfo("DT.data", data);
        // 단가 재확인 및 보정을 위한 쿼리
        //DateTimeFormatter hrFormatter = DateTimeFormatter.ofPattern("HH");
        //CsmsUpc upc = csmsUpcRepository.findByKeyRechgstIDAndKeyRechgrIDAndKeyUserTypeCdAndHr(info.getRechgstId(), info.getRechgrId(), getUserType(data.getIdTag()), data.getTimestamp().format(hrFormatter)).orElse(null);
        //info.addHandlerProgressInfo("현시간 단가[v_csms_upc]", upc);
        // // 인증 마스터 조회
        // CsmsCert cert = null;
        // if(!StringUtils.hasText(data.getIdTag()))
        // {
        //     info.addToCallError(ErrorCode.InternalError, "인증 마스터 정보를 찾을 수 없습니다. (IdTag 값이 올바르지 않습니다.)", "IdTag : " + data.getIdTag());
        //     return;
        // }
        // if(StringUtils.hasText(data.getIdTag()))
        // {
        //     if(UserType.idTagOf(data.getIdTag()) == UserType.C){
        //         cert = csmsCertRepository.findByUserTypeCdAndCertCont(data.getUserType(), data.getCertCont()).orElse(null);
        //         info.addHandlerProgressInfo("인증마스터[v_csms_cert]", cert);
        //     }
        // }
        // if(cert == null && UserType.idTagOf(data.getIdTag()) == UserType.C)
        // {
        //     info.addToCallError(ErrorCode.InternalError, "인증 마스터 정보를 찾을 수 없습니다. (IdTag 값으로 인증 마스터 정보 검색 결과가 존재하지 않습니다.)", "IdTag : " + data.getIdTag());
        //     return;
        // }
        String uniqDicKey = master.getKey().getRechgstID() + master.getKey().getRechgrID() + data.getConnectorId();
        try {
            if (!handlerUtility.getCertKeyDictionary().containsKey(uniqDicKey)) { // 포함되지 않았을 때
                // rest서버에서 기존 Certify_Key 가 휘발된 경우 체크로직추가하여 해당 트랜잭션키 Insert
                OperRechgrStatus rechgrStatus = operRechgrStatusRepository
                        .findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrIdAndKey_CnnctrIdOrderByRegDttmDesc(
                                master.getKey().getCorpID(), master.getKey().getRechgstID(), master.getKey().getRechgrID(), data.getConnectorId()).orElse(null);
                handlerUtility.setChargeType(master.getKey().getRechgrID(), master.getKey().getRechgstID(), data.getConnectorId());
                if (rechgrStatus != null && rechgrStatus.getRechgStatusCd().equals("CHARGING")) {
                    handlerUtility.getCertKeyDictionary().put(uniqDicKey, rechgrStatus.getCertKey());
                }
            }

        } catch (Exception e) {
            info.addHandlerProgressInfo("metervalues_certifyKey_Error", e.toString());
        }

        // 이력저장
        OperRechgngHist latestHist = operRechgngHistRepository.findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDOrderByKey_RegDttmDesc(
                        master.getKey().getCorpID()
                        ,master.getKey().getRechgstID()
                        ,master.getKey().getRechgrID()
                        ,data.getConnectorId()
                )
                .orElse(null);
        if(latestHist != null)
            info.addHandlerProgressInfo("최근 이력[oper_rechgng_hist]", latestHist);
        
        OperRechgngHist hist = OperRechgngHist.newInstance(master, data, getUserNoByIdtag(data.getIdTag(), master),0.0 ); // slprcUpc 변경필요
        

        info.addHandlerProgressInfo("이력 저장[oper_rechgng_hist]", hist);
        operRechgngHistRepository.save(hist);
        OperRechgngHist.Key amtKey = OperRechgngHist.Key.builder()
                .corpID(master.getKey().getCorpID())
                .rechgstID(info.getRechgstId())
                .rechgrID(info.getRechgrId())
                .cnnctrID(data.getConnectorId())
                .build();
        List<OperRechgngHist> amtTargets = operRechgngHistRepository.findAllForStopTransaction(amtKey,
                data.getTransactionId());

        // 충전 이력 저장 (h_charge_inprogress)
        HChargeInprogress hChargeInprogress = new HChargeInprogress();
        hChargeInprogress.setBatteryChargeElectric(hist.getPower());//전압 * 전류
        hChargeInprogress.setBatteryChargeVoltage(hist.getEps());// 전압
        hChargeInprogress.setBatteryStatus(3); // 충전중 == RUN == 3;
        hChargeInprogress.setBatteryTemperature(0);//온도는 없으니 0
        hChargeInprogress.setCertifyKey(handlerUtility.getCertKeyDictionary().get(uniqDicKey)); // 인증 키
        hChargeInprogress.setChargeRemainTime(Integer.parseInt(hist.getRemnHr())); // 충전 남은 시간
        hChargeInprogress.setChargerId(Integer.parseInt(hist.getKey().getRechgrID())); //충전기 id
        hChargeInprogress.setChargerType(handlerUtility.getChargetType()); // 충전기 타입
        hChargeInprogress.setCreatedAt(ServerConfig.now());
        hChargeInprogress.setCurrentBatteryCapacity(hist.getBtrRm()); // soc
        hChargeInprogress.setCurrentChargeDischargeAmount(hist.getRechgWh() != null ? hist.getRechgWh().floatValue() : 0.0f); // 현재충전량
        hChargeInprogress.setCurrentChargeDischargeCost(OperRechgngHist.totalRechgAmt(amtTargets).intValue());// 금액 (단가 * 충전량)
        hChargeInprogress.setCurrentChargeDischargeUnitPrice(hist.getSlprcUpc() != null ? hist.getSlprcUpc().floatValue() : 0.0f); //단가 slprc_upc
        hChargeInprogress.setOutletId(Integer.parseInt(hist.getKey().getCnnctrID())); // 충전건 id
        hChargeInprogress.setReserved("0000"); // 남는 데이터 [크기? 길이?] 남겨두기
        hChargeInprogress.setStationCode(hist.getKey().getRechgstID());
        hChargeInprogress.setTotalBatteryCapacity(0);
        hChargeInprogress.setUpdatedAt(ServerConfig.now());
        hChargeInprogress.setVehicleSoc(hist.getBtrRm()); //soc

        info.addHandlerProgressInfo("이력 저장[h_charge_inprogress]", hChargeInprogress);
        hChargeInprogressRepository.save(hChargeInprogress);


        // 응답 data
        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(DataTransferStatus.Accepted);
        conf.setData("{}");
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    @Override
    public void unitprice(ReqHandleInfo<DataTransferRequest> info) {
        // 충전기 마스터
        CsmsBoot master = info.getMaster();
        
        // 기존 단가 마스터 조회
        DateTimeFormatter hrFormatter = DateTimeFormatter.ofPattern("H");
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("M");
        int hour = Integer.parseInt(ZonedDateTime.now().format(hrFormatter));
        //List<CsmsUpc> upcList = csmsUpcRepository.findAllByKeyRechgstIDAndKeyRechgrIDAndKeyCorpIDAndHr(master.getKey().getRechgstID(), master.getKey().getRechgrID(), master.getKey().getCorpID(), ZonedDateTime.now().format(hrFormatter));
        
        //모던텍 단가 마스터로 변경필요함. 1. 법인-tb_unit_price_detail  2. 회원-unit_price_detail  3. 비회원-unit_price_detail  4. 환경부- tb_member_roaming
        //1. 법인 tb_unit_price_detail 조회
        
        int month = Integer.parseInt(ZonedDateTime.now().format(monthFormatter));
        int updQuarter = 0;
        // 계절별 단가를 위한 세팅
        if(month >= 3 & month <= 5){
            updQuarter = 1;
        }else if(month >= 6 & month <= 8){
            updQuarter = 2;
        }else if(month >= 9 & month <= 10){
            updQuarter = 3;
        }else if(month >= 11 || month <= 2 ){
            updQuarter = 4;
        }

        TbUnitPrice tbUnitPrice = tbUnitPriceRepository.findBySid(master.getKey().getRechgstID()).orElse(null);
        TbUnitPriceDetail tbUnitPriceDetail = null;
        if(tbUnitPrice != null){
            tbUnitPriceDetail = tbUnitPriceDetailRepository.findByUpIdxAndUpdQuarterAndUpdHour(tbUnitPrice.getUpIdx(), updQuarter, hour).orElse(null);
        }
        info.addHandlerProgressInfo("법인회원 단가[TbUnitPriceDetail]", tbUnitPriceDetail);
        Map<String, Object> confData= new HashMap<>();
        List<Map<String, Object>> confDataList = new ArrayList<>();
        if(tbUnitPriceDetail != null){
            confData.put("UserTypeCd",UserType.C);
            confData.put("RechgType", "DC");
            confData.put("UnitPrice", tbUnitPriceDetail.getUpdDetail());
            confData.put("CrtrUnitPrice", tbUnitPriceDetail.getUpdDetail());
            confDataList.add(confData);
        }
        

        //2. 회원 ,3 비회원 unit_price detail 조회
        Charger charger = chargerRepository.findByChargerIdAndStationCodeAndOutletId(Integer.parseInt(master.getKey().getRechgrID()), master.getKey().getRechgstID(), 1).orElse(null);
        //UnitPrice unitPrice = unitPriceRepository.findById(charger.getUnitPriceUID()).orElse(null);
        // 기존 리스트 방식으로 처리했으나 id 키값이 설정되어있지 않아 중복되는 에러로 인한 수정
        // divide 회원구분 0 : 비회원, 1: 회원
        if(charger != null){

            UnitPriceDetail upDetailNonMember = unitPriceDetailRepository.findById_UidAndId_DivideAndId_Hour(charger.getUnitPriceUID(), 0, hour).orElse(null);
            if(upDetailNonMember != null) {//리스트가 비어있지 않으면
                info.addHandlerProgressInfo("비회원 단가[UnitPriceDetail-0]", upDetailNonMember);
                confData = new HashMap<>();
                confData.put("UserTypeCd",UserType.N);
                confData.put("RechgType", "DC");
                confData.put("UnitPrice", upDetailNonMember.getPrice());
                confData.put("CrtrUnitPrice", upDetailNonMember.getPrice());
                confDataList.add(confData);

            }

            UnitPriceDetail upDetailMember = unitPriceDetailRepository.findById_UidAndId_DivideAndId_Hour(charger.getUnitPriceUID(), 1, hour).orElse(null);
            if(upDetailMember != null) {//리스트가 비어있지 않으면
                info.addHandlerProgressInfo("회원 단가[UnitPriceDetail-1]", upDetailMember);
                confData = new HashMap<>();
                confData.put("UserTypeCd",UserType.M);
                confData.put("RechgType", "DC");
                confData.put("UnitPrice", upDetailMember.getPrice());
                confData.put("CrtrUnitPrice", upDetailMember.getPrice());
                confDataList.add(confData);

            }

        }

        //for(CsmsUpc upc : upcList){
            //info.addHandlerProgressInfo("단가마스터[v_csms_upc]", upc);
            //DataTransferRequest payload = info.getPayloadInstance();

            // // 이력 저장
            // DataTransferStatus status = upc != null ? DataTransferStatus.Accepted : DataTransferStatus.Rejected;
            // DTUnitpriceTR tr = new DTUnitpriceTR();
            // DTUnitpriceTR.Key trKey = DTUnitpriceTR.Key.builder()
            //         .rechgstID(info.getRechgstId())
            //         .rechgrID(info.getRechgrId())
            //         .cpvendor(upc != null ? upc.getCpvendor() : payload.getVendorId())
            //         .regDttm(ServerConfig.now())
            //         .build();
            // tr.setKey(trKey);
            // tr.setApplyResult(status == DataTransferStatus.Accepted ? "Y" : "N");
            // tr.setUuid(info.getMsgId());
            // tr.setCorpID(master.getKey().getCorpID());
            // if(upc != null)
            // {
            //     tr.setUserTypeCd(upc.getKey().getUserTypeCd());
            //     tr.setSlprcUpc(upc.getSlprcUpc());
            //     tr.setUpcDivCd(upc.getUpcDivCd());
            //     tr.setRechgTypeCd(upc.getKey().getRechgTypeCd());
            //     tr.setApplyDttm(upc.getApplyDttm());
            //     tr.setCrtrUnitprice(upc.getKepcoUpc());
            // }
            // info.addHandlerProgressInfo("이력 저장[tb_dt_unitprice_tr]",tr);
            // dtUnitpriceTRRepository.save(tr);
            // 응답 data
           
        //}
        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(DataTransferStatus.Accepted);
        conf.setData(ServerConfig.packPayload(confDataList).toString());
        
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    @Override
    public void changemode(ReqHandleInfo<DataTransferRequest> info) {
        DataTransferRequest payload = info.getPayloadInstance();

        // 이력조회
        OperRechgModeHist hist = operRechgModeHistRepository.findByUuid(info.getMsgId()).orElse(null);
        info.addHandlerProgressInfo("이력 조회[oper_rechg_mod_hist]", hist);
        if(hist == null)
        {
            DataTransferChangeModeModel data = (DataTransferChangeModeModel) getPayloadData(info);
            hist = new OperRechgModeHist();
            OperRechgModeHist.Key key = OperRechgModeHist.Key.builder()
                    .corpID(data.getCorpId())
                    .rechgstID(data.getRechgstId())
                    .rechgrID(data.getRechgrId())
                    .cnnctrId(data.getCnnctrId())
                    .rfltDttm(ServerConfig.now())
                    .build();
            hist.setKey(key);
            hist.setRegUserNo(data.getRechgstId() + data.getRechgrId() + data.getCnnctrId());
            hist.setRegDttm(ServerConfig.now());
            hist.setPrcsUserNo(hist.getRegUserNo());
            hist.setPrcsDttm(hist.getRegDttm());
            hist.setRechgAmt(data.getRechgAmt());
            hist.setRechgElec(data.getRechgElec());
            hist.setHh00(data.getHH00());
            hist.setHh01(data.getHH01());
            hist.setHh02(data.getHH02());
            hist.setHh03(data.getHH03());
            hist.setHh04(data.getHH04());
            hist.setHh05(data.getHH05());
            hist.setHh06(data.getHH06());
            hist.setHh07(data.getHH07());
            hist.setHh08(data.getHH08());
            hist.setHh09(data.getHH09());
            hist.setHh10(data.getHH10());
            hist.setHh11(data.getHH11());
            hist.setHh12(data.getHH12());
            hist.setHh13(data.getHH13());
            hist.setHh14(data.getHH14());
            hist.setHh15(data.getHH15());
            hist.setHh16(data.getHH16());
            hist.setHh17(data.getHH17());
            hist.setHh18(data.getHH18());
            hist.setHh19(data.getHH19());
            hist.setHh20(data.getHH20());
            hist.setHh21(data.getHH21());
            hist.setHh22(data.getHH22());
            hist.setHh23(data.getHH23());
            hist.setUuid(UUID.randomUUID().toString());
        }
        hist.setAplcnRslt(payload.getStatus());
        info.addHandlerProgressInfo("이력 저장[oper_rechg_mod_hist]", hist);
        operRechgModeHistRepository.save(hist);

        // 응답 data
        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(DataTransferStatus.Accepted);
        conf.setData("{}}");
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    @Override
    public void statusnoti(ReqHandleInfo<DataTransferRequest> info) {
        // 충전기 마스터 조회
        CsmsBoot master = info.getMaster();
        DataTransferStatusNotiModel model = (DataTransferStatusNotiModel) getPayloadData(info);

        // Call Procedure
        SpStatusModRegResult spResult = statusModRegService.statusModReg(master, model.getConnectorId(), model.getStatus());
        {
            Map<String, Object> spParams = new HashMap<>();
            spParams.put("_CORP_ID", master.getKey().getCorpID());
            spParams.put("_RECHGST_ID", master.getKey().getRechgstID());
            spParams.put("_RECHGR_ID", master.getKey().getRechgrID());
            spParams.put("_CNNCTR_ID", model.getConnectorId());
            spParams.put("_MODE", model.getStatus());
            info.addHandlerProgressInfo("Procedure 호출[SP_STATUS_MODE_REG]", spParams);
        }

        // 응답 data
        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(spResult == null ? DataTransferStatus.Rejected : DataTransferStatus.Accepted);
        conf.setData(spResult == null ? "{}" : ServerConfig.packPayload(spResult).toString());
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    @Override
    public void payment(ReqHandleInfo<DataTransferRequest> info) {
        // 충전기 마스터
        CsmsBoot master = info.getMaster();
        DataTransferPaymentModel payload = (DataTransferPaymentModel) getPayloadData(info);
        //앱결제 : A인지 단말기결제 : D인지 구분
        String stlmDiv = "D";
//        if(payload.getPaymentInfo().getTid() == ""){
//            stlmDiv = "A";
//        }
        // 이력 저장
        {
            OperStlmHist hist = new OperStlmHist();
            OperStlmHist.Key key = OperStlmHist.Key.builder()
                    .stlmDiv(stlmDiv)
                    .stlmMngNo("" + payload.getPaymentInfo().getTid())
                    .stlmReqDttm(payload.getTimestamp().withZoneSameLocal(ZoneId.of(ServerConfig.timeZone)))
                    .stlmStatus(payload.getPaymentInfo().getTrantype())
                    .build();
            if(!StringUtils.hasText(payload.getPaymentInfo().getTid()))
                key.setStlmMngNo("0");
            hist.setKey(key);
            hist.setRechgstId(info.getRechgstId());
            hist.setRechgrId(info.getRechgrId());
            hist.setCnnctrId("" + payload.getConnectorId());
            hist.setTrnId(payload.getTransactionId());
            if(payload.getTransactionId() == 0){
                hist.setTrnId(transactionIdManager.getNextTransactionId(info.getRechgstId(), info.getRechgrId()));
            }
            

            hist.setIDTAG(payload.getIdTag());
            hist.setErrCode(payload.getPaymentInfo().getErrcode());
            hist.setCardNo(payload.getPaymentInfo().getCardno());
            hist.setHalbuMnby(payload.getPaymentInfo().getHalbu());
            hist.setTAmt(payload.getPaymentInfo().getTamt());
            hist.setTrnDate(payload.getPaymentInfo().getTrandate());
            hist.setTrnTime(payload.getPaymentInfo().getTrantime());
            hist.setAuthNo(payload.getPaymentInfo().getAuthno());
            hist.setMerNo(payload.getPaymentInfo().getMerno());
            hist.setTranSerial(payload.getPaymentInfo().getTran_serial());
            hist.setStlInst(payload.getPaymentInfo().getStlinst());
            hist.setReqInst(payload.getPaymentInfo().getReqinst());
            info.addHandlerProgressInfo("이력 저장[oper_stlm_hist]", hist);
            operStlmHistRepository.save(hist);

            dateConverter = new DateConverter();
            //h_payment 이력 저장
            HPayment paymentHist = new HPayment(); // HPayment DTO객체생성
            paymentHist.setApprovalNum(payload.getPaymentInfo().getAuthno()); // 승인번호
            paymentHist.setApprovalUniqueNum(dateConverter.generateUniqNum()); // 승인유일번호(년월일시분초 12자리)
            paymentHist.setCardResponseCode("00"); // TODO: 카드결제응답코드
            paymentHist.setCardResponseMessage(""); // TODO: 카드결제 메세지
            paymentHist.setCertifyKey(handlerUtility.getCertKeyDictionary().get(master.getKey().getRechgstID() + master.getKey().getRechgrID() + payload.getConnectorId())); // 인증키
            paymentHist.setChargerId(Integer.parseInt(info.getRechgrId())); // 충전기아이디
            paymentHist.setChargerType(handlerUtility.getChargetType()); // 충전기타입
            paymentHist.setChargingCost(payload.getPaymentInfo().getTamt()); // 결제금액
            paymentHist.setChargingWattage(0); // TODO: 충전전압
            //paymentHist.setDelimiter(Integer.parseInt(payload.getPaymentInfo().getTrantype()));
            if(payload.getPaymentInfo().getTrantype().equals("0210")) { // 선결제
                paymentHist.setDelimiter(1);
            } else if(payload.getPaymentInfo().getTrantype().equals("0430")) { //
                paymentHist.setDelimiter(3);
            } else { // 부분취소
                paymentHist.setDelimiter(4);
            }
            paymentHist.setOriginTransactionDate(payload.getTimestamp().withZoneSameLocal(ZoneId.of(ServerConfig.timeZone))); //실거래일자 - 확인필요(정확한 의미파악)
            paymentHist.setOutletId(Integer.parseInt("" + payload.getConnectorId())); // 충전건아이디
            // 아래 ↓ :: DataTransfer(payment).data.errcode를 단말기 응답 코드로 적재
            if(payload.getPaymentInfo().getErrcode().isEmpty())
                paymentHist.setPaymentResponseCode(0);
            else
                paymentHist.setPaymentResponseCode(Integer.parseInt(payload.getPaymentInfo().getErrcode()));
            paymentHist.setReceivedAt(payload.getTimestamp().withZoneSameLocal(ZoneId.of(ServerConfig.timeZone))); // 확인필요
            paymentHist.setStationCode(info.getRechgstId()); // 충전소아이디
            paymentHist.setTransactionDate(payload.getTimestamp().withZoneSameLocal(ZoneId.of(ServerConfig.timeZone))); // 거래일자
            info.addHandlerProgressInfo("이력 저장[h_payment]", paymentHist);
            hPaymentRepository.save(paymentHist);
    
        }

        // 응답 data
        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(DataTransferStatus.Accepted);
        conf.setData("{}");
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    @Override
    public void appQRCodePayment(ReqHandleInfo<DataTransferRequest> info) {
        DataTransferAppQRCodePaymentModel payload = (DataTransferAppQRCodePaymentModel) getPayloadData(info);

        // todo : qrData 생성
        String qrData = "not_implementated_yet";

        // 응답 data
        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(DataTransferStatus.Rejected);
        Map<String, String> data = new HashMap<>();
        data.put("qrdata", qrData);
        conf.setData(ServerConfig.packPayload(data).toString());
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    @Override
    public void chargingAlarm(ReqHandleInfo<DataTransferRequest> info) {
        // 충전기 마스터 조회
        CsmsBoot master = info.getMaster();
        DataTransferChargingAlarmModel payload = (DataTransferChargingAlarmModel) getPayloadData(info);
        //
        //public enum chargingAlarm
        //{
        //    Start = 1, 충전시작
        //    Target = 2, 목표충전근접도달
        //    Stop = 3, 충전완료
        //}
        // 이력 저장
        StarttrTR starttrHist = starttrTRRepository.findByRechgstIDAndRechgrIDAndCnnctrIdAndTranId(info.getRechgstId(), info.getRechgrId(),payload.getConnectorId().toString(), payload.getTransactionId()).orElse(null);
        if(starttrHist != null){
            String idTag = payload.getIdTag();

            /// isNuro
            boolean isNuro = nuroService.isNuro(info, info.getRechgstId());

            if(isNuro){
                /// 뉴로 모빌리티 충전소일 경우
                if(UserType.M == getUserType(idTag)) {
                    /// 1. TokenId: payload.getIdTag() 이걸로 tb_uesrs 테이블 조회 후 phone_num 가져와서 저장
                    idTag = idTag.substring(1);
                    TbUsers tbUsers = tbUsersRepository.findByTokenId(idTag);
                    String phone = tbUsers.getPhone();
                    starttrHist.setTelNo(phone);
                    info.addHandleAdditionalInfo("뉴로 회원 확인", "모바일 회원");
                }
                else if(UserType.K == getUserType(idTag)) {
                    /// 2. CardNumber: payload.getIdTag() 이걸로 tb_membership_card 테이블 조회 하고 token_id 가지고 와서 tb_uesrs 테이블 조회 후 phone_num 가져와서 저장
                    idTag = idTag.substring(1);
                    TbMembershipCard tbMembershipCard = tbMembershipCardRepository.findByCardNumber(idTag);

                    if(tbMembershipCard == null){
                        info.addHandleAdditionalInfo("뉴로 회원 확인", "타사 회원카드");

                        // callResult 정보 전송
                        DataTransferConfirmation conf = new DataTransferConfirmation();
                        conf.setStatus(DataTransferStatus.Accepted);
                        conf.setData("{}");
                        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
                        return;
                    }

                    TbUsers tbUsers = tbUsersRepository.findByTokenId(tbMembershipCard.getTokenId());
                    String phone = tbUsers.getPhone();
                    starttrHist.setTelNo(phone);
                    info.addHandleAdditionalInfo("뉴로 회원 확인", "뉴로 회원카드");
                }else if(UserType.N == getUserType(idTag)){
                    starttrHist.setTelNo(payload.getPhoneNum());
                    info.addHandleAdditionalInfo("뉴로 회원 확인", "비회원 신용카드");
                }
            }else{
                /// 모던텍 충전소일 경우
                if(UserType.N == getUserType(idTag))
                    starttrHist.setTelNo(payload.getPhoneNum());
            }
            /// 이력적제
            starttrTRRepository.save(starttrHist);
        }
        DateTimeFormatter dt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // RestTemplate 객체 생성
        RestTemplate restTemplate = new RestTemplate();

        String csmsUrl = "";
        if(port == 10002) {  // TEST 10002 포트 서버일 경우
            csmsUrl = "http://restapi.moderntec.kr:8089";
        }else{
            csmsUrl = "https://restapi.moderntec.kr";
        }

        Map<String, Object> requestBody = new HashMap<>();
        //충전완료 이력
        OperRechgHist operRechgHist = operRechgHistRepository.findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDOrderByRegDttmDesc(master.getKey().getCorpID(), info.getRechgstId(), info.getRechgrId(), payload.getConnectorId().toString()).orElse(null);
        ChargeStation chargeStation = chargeStationRepository.findByStationId(info.getRechgstId()).orElse(null);
        //선결제 이력
        OperStlmHist StartPayment = operStlmHistRepository.findFirstByKey_StlmStatusAndRechgstIdAndRechgrIdAndCnnctrIdAndTrnIdOrderByKey_StlmReqDttmDesc(PaymentTrantType.PaymentSuccess.getCode(), info.getRechgstId(), info.getRechgrId(), payload.getConnectorId().toString(), payload.getTransactionId()).orElse(null);
        if(payload.getMsgType() == 1 && starttrHist != null){
            requestBody.put("receiver_1",starttrHist.getTelNo());                                //수신자 연락처
            requestBody.put("stationName", chargeStation.getNameKr());                                 //충전소 명
            requestBody.put("chargerId", info.getRechgrId());                                    //충전기 아이디
            requestBody.put("outletId", payload.getConnectorId());                               //커넥터 아이디
            requestBody.put("chargStartTime", dt.format(operRechgHist.getKey().getRechgStartDttm().toInstant()
                    .atZone(ZoneId.systemDefault())));       //충전시작 시간
            if(StartPayment != null){
                requestBody.put("chargingCost", StartPayment.getTAmt());                            //선결제금액
            }else{
                requestBody.put("chargingCost", "");                                                //선결제금액
            }
            requestBody.put("usePoint", "0");                                              //사용포인트
            csmsUrl = csmsUrl + "/v1/approval-message";
            //csmsUrl = "http://localhost:8080/v1/approval-message";
        }

        if(payload.getMsgType() == 3 && starttrHist != null && operRechgHist != null ) { // 3 = 충전완료
            // 요청 바디 생성
            //부분취소 이력
            OperStlmHist StopPayment = operStlmHistRepository.findFirstByKey_StlmStatusAndRechgstIdAndRechgrIdAndCnnctrIdAndTrnIdOrderByKey_StlmReqDttmDesc(PaymentTrantType.PartialCancel.getCode(), info.getRechgstId(), info.getRechgrId(), payload.getConnectorId().toString(), payload.getTransactionId()).orElse(null);
            requestBody.put("receiver_1",starttrHist.getTelNo());                           //수신자 연락처
            requestBody.put("stationName", chargeStation.getNameKr());                            //충전소 명
            requestBody.put("chargerId", info.getRechgrId());                               //충전기 아이디
            requestBody.put("outletId", payload.getConnectorId());                          //커넥터 아이디

            requestBody.put("chargStartTime", dt.format(operRechgHist.getKey().getRechgStartDttm().toInstant()
                    .atZone(ZoneId.systemDefault())));  //충전시작 시간
            requestBody.put("chargeEndTime", dt.format(operRechgHist.getRechgEndDttm().toInstant()
                    .atZone(ZoneId.systemDefault()))); //충전종료 시간
            requestBody.put("chargeDischargeAmount", operRechgHist.getRechgWh());           //충전량
            long truncatedValue = (long) Math.floor(operRechgHist.getRechgAmt());
            requestBody.put("chargeDischargeFare",truncatedValue);        //충전금액
            if(StartPayment != null){
                requestBody.put("chargingCost", StartPayment.getTAmt());                        //선결제금액
                requestBody.put("cancelCost", StopPayment.getTAmt());                           //부분취소금액
            }else{
                requestBody.put("chargingCost", "");                        //선결제금액
                requestBody.put("cancelCost", "");                           //부분취소금액
            }
            csmsUrl = csmsUrl + "/v1/complete-message";
            //csmsUrl = "http://localhost:8080/v1/complete-message";
        }
        // 요청 헤더 생성
        HttpHeaders headers = new HttpHeaders();
        headers.add("Authorization", "1234qwer");
        headers.setContentType(MediaType.APPLICATION_JSON);
        // 요청 객체 생성
        HttpEntity<Map<String, Object>> csmsRequestEntity = new HttpEntity<>(requestBody, headers);

        // POST 요청 보내기
        try {
            // 관제호출 처리
            String csmsResponse = restTemplate.postForObject(csmsUrl, csmsRequestEntity, String.class);
            info.addHandleAdditionalInfo("Api 호출 응답:", csmsResponse);
        } catch (Exception e) {
            info.addHandleAdditionalInfo("API호출 에러 : ", e.toString());
        }
        
        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(DataTransferStatus.Accepted);
        conf.setData("{}");
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    @Override
    public void authorize(ReqHandleInfo<DataTransferRequest> info) {
        CsmsBoot master = info.getMaster();
        DataTransferAuthorizeModel payload = (DataTransferAuthorizeModel) getPayloadData(info);

        boolean successGetUnitPrice = false;
        boolean isException = false;

        // 1) 공통 준비
        final String rawIdTag = payload.getIdTag();
            if (rawIdTag == null || rawIdTag.isBlank()) { isException = true; }
        final String idTag = handlerUtility.normalizeIdTag(rawIdTag).orElse(null);
            if (idTag == null) { isException = true; }
        final UserType userType = getUserType(rawIdTag); // 원문 기준 판별 유지
        final String chargerIdStr = master.getKey().getRechgrID();
        final String stationCode = master.getKey().getRechgstID();
        final Integer chargerId = handlerUtility.tryParseInt(chargerIdStr).orElse(null);
            if (chargerId == null) { isException = true; }
        final Charger charger = chargerRepository.findByChargerIdAndStationCodeAndOutletId(chargerId, stationCode, payload.getConnectorId()).orElse(null);
        final ChargeStation chargeStation = chargeStationRepository.findByStationId(stationCode).orElse(null);
            if (chargeStation == null) { isException = true; }
        final Integer companyId = chargeStation.getCompanyID();
        final TbUserAuth userAuth = tbUserAuthRepository.findByUserCardNo(idTag).orElse(null);
        final String tokenId = tbMembershipCardRepository .findFirstByCardNumberAndCardStatus(idTag, "1").map(TbMembershipCard::getTokenId).orElse(null);
        DateTimeFormatter hrFormatter = DateTimeFormatter.ofPattern("H");
        int hour = Integer.parseInt(ZonedDateTime.now().format(hrFormatter));

        Map<String, Object> data = new HashMap<>();

        if (!isException) {
            if (handlerUtility.isMemberCase(userType, chargeStation, tokenId)) {
                // 멤버십 단가
                if (charger != null) {
                    UnitPriceDetail up = unitPriceDetailRepository.findById_UidAndId_DivideAndId_Hour(charger.getUnitPriceUID(), 1 /* DIV_MEMBER */, hour).orElse(null);

                    if (up != null) {
                        info.addHandlerProgressInfo("DT_Authorize 멤버십 단가", up);
                        data.put("corporationName", "모던텍");
                        data.put("roamingPrice", up.getPrice());
                        data.put("enableRoaming", "1");
                        if (userAuth != null) {
                            data.put("cardStatus", userAuth.getCardStopStatus());
                        }
                        successGetUnitPrice = true;
                    }
                }
            } else {
                // 로밍 단가
                if (userAuth != null && charger != null && charger.getChargerCapacity() != null) {
                    final String businessId = userAuth.getBusinessId();
                    final ZonedDateTime today = ServerConfig.now(); // 반환 타입이 LocalDate라고 가정(확실하지 않음)
                    final TbRoamingDate roamingDate = tbroamingDateRepository.findFirstByBusinessIdAndCompanyIdAndDate(businessId, companyId, today).orElse(null);

                    if (roamingDate != null) {
                        final int roamingIdx = roamingDate.getKey().getRoamingIdx();

                        final TbRoamingPrice rPrice = tbroamingPriceRepository.findFirstByBusinessIdAndCompanyIdAndRomaingIdxAndWatt(businessId, companyId, roamingIdx, charger.getChargerCapacity()).orElse(null);

                        if (rPrice != null) {
                            final String businessName = rPrice.getBusinessName();
                            final Double calcPrice = rPrice.getRoamingPrice();

                            data.put("corporationName", businessName);
                            data.put("roamingPrice", calcPrice);
                            data.put("enableRoaming", (businessName == null || businessName.isBlank()) ? "0" : "1");
                            data.put("cardStatus", userAuth.getCardStopStatus());

                            successGetUnitPrice = true;
                        }
                    }
                }
            }

            // 3) 인증 이력 적재 (K 타입 정책)
            if (userType == UserType.K) {
                HCertify certifyTr = new HCertify();
                certifyTr.setCertType(0);
                if (userAuth != null) {
                    certifyTr.setCertOperatorBy(BusinessId.toBusinessCode(userAuth.getBusinessId()));
                    certifyTr.setCertDivier(BusinessId.toBusinessCode(userAuth.getBusinessId()));
                } else {
                    // userAuth 없을 때의 기본값/정책 결정 필요(확실하지 않음)
                    certifyTr.setCertOperatorBy(0);
                    certifyTr.setCertDivier(0);
                }
                certifyTr.setCertNum(getCertCont(rawIdTag));
                // 위에서 최종 계산된 로직 기준: 단가 성공 여부로 인증결과 매핑 (정책 재검토 가능)
                certifyTr.setCertResult(successGetUnitPrice ? 1 : 0);
                certifyTr.setChargerId(chargerId);
                certifyTr.setChargerType(handlerUtility.getChargetType());
                certifyTr.setReceivedAt(ServerConfig.now());
                certifyTr.setRoamingData("");
                certifyTr.setRoamingReturn(0);
                certifyTr.setStationCode(stationCode);
                certifyTr.setOutletId(payload.getConnectorId());
                certifyTr.setPassword("");

                info.addHandlerProgressInfo("StartTr시 인증 이력 저장[h_certify]", certifyTr);
                hCertifyRepository.save(certifyTr);
            }
        }

        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(successGetUnitPrice ? DataTransferStatus.Accepted : DataTransferStatus.Rejected);
        conf.setData(successGetUnitPrice ? ServerConfig.packPayload(data).toString() : "{}");
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    @Override
    public void qrStatus(ReqHandleInfo<DataTransferRequest> info) {
        // TODO :: 추후 QR Status 응답에 대한 로직 설계 검토

        // 응답 data
        DataTransferConfirmation conf = new DataTransferConfirmation();
        conf.setStatus(DataTransferStatus.Accepted);
        conf.setData("{}");
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }
}
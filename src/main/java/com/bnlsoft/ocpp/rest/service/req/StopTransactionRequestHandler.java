package com.bnlsoft.ocpp.rest.service.req;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import com.bnlsoft.ocpp.rest.me_rest_api.dto.MeChargerHistoryDto;
import com.bnlsoft.ocpp.rest.me_rest_api.service.MeRestApiClient;
import com.bnlsoft.ocpp.rest.mog_database.dto.*;
import com.bnlsoft.ocpp.rest.mog_database.repository.*;
import com.bnlsoft.ocpp.rest.service.NuroService;
import com.ocpp.std.v16.type.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgngHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatus;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperStlmHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.StarttrTR;
import com.bnlsoft.ocpp.rest.ms_database.dto.domain.UpcDivCode;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsCertRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsUpcRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgngHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperStlmHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.StarttrTRRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.req.common.HandlerUtility;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.StopTransactionConfirmation;
import com.ocpp.std.v16.req.StopTransactionRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class StopTransactionRequestHandler implements WebSocketInitiatedOcppReqHandler<StopTransactionRequest> {
    private final CsmsCertRepository csmsCertRepository;
    private final StarttrTRRepository starttrTRRepository;
    private final CsmsUpcRepository csmsUpcRepository;
    private final OperRechgHistRepository operRechgHistRepository;
    private final OperRechgngHistRepository operRechgngHistRepository;
    private final OperStlmHistRepository operStlmHistRepository;
    private final OperRechgrStatusRepository operRechgrStatusRepository;
    private final JdbcTemplate jdbcTemplate;

    private final TbPaymentDetailsRepository tbPaymentDetailsRepository;
    private final TbPaymentApproveRepository tbPaymentApproveRepository;
    private final TbPaymentCancelRepayRepository tbPaymentCancelRepayRepository;
    private final TbCarStatusRepository tbCarStatusRepository;
    private final HChargeStartRepository hChargeStartRepository;
    private final TbUserAuthRepository tbUserAuthRepository;
    private final TbMembershipCardRepository tbMembershipCardRepository;
    private final TbPaymentRepository tbPaymentRepository;
    private final TbPaymentStatusRepository tbPaymentStatusRepository;
    
    private final HChargeCompleteRepository hChargeCompleteRepository;
    private final ChargeStationRepository chargeStationRepository;
    private final HandlerUtility handlerUtility;
    private final MeRestApiClient meRestApiClient;
    private final TbUsersRepository tbUsersRepository;
    private final NuroService nuroService;

    @Value("${server.port}")
    private int port;

    @Override
    public Class<StopTransactionRequest> getPayloadType() {
        return StopTransactionRequest.class;
    }

    @Override
    public boolean isChargerMasterRequired(ReqHandleInfo<StopTransactionRequest> info) {
        return true;
    }

    private UserType getUserType(String idTag) {
        return UserType.idTagOf(idTag.substring(0, 1));
    }

    private String getCertCont(String idTag) {
        return idTag.substring(1);
    }

    private String getTimeStamp(ZonedDateTime time) {
        if (time == null)
            return "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return time.format(formatter);
    }

    private String getFloorDecimaltoString(double value) {
        return Double.toString(Math.floor(value * 100) / 100.0);
    }

    @Override
    public void handleMessage(ReqHandleInfo<StopTransactionRequest> info) {
        // 충전기 마스터 조회
        CsmsBoot master = info.getMaster();
        StopTransactionRequest payload = info.getPayloadInstance();

        // 트랜잭션 시작 이력
        StarttrTR tran = starttrTRRepository.findByRechgstIDAndRechgrIDAndTranId(info.getRechgstId(),
                info.getRechgrId(), payload.getTransactionId()).orElse(null);
        info.addHandlerProgressInfo("트랜잭션 시작 이력[tb_starttr_tr]", tran);
        if (tran == null) {
            info.addToCallError(ErrorCode.InternalError, "트랜잭션 시작 이력을 찾을 수 없습니다.",
                    "id " + info.getRechgstId() + " + " + info.getRechgrId() + payload.getTransactionId());
            return;
        }


        ///=========================================================================================================================================================
        ///  1.충전 관련 이력 적제

        String fullIdTag = payload.getIdTag();
        UserType userType = getUserType(fullIdTag);
        String idTag = getCertCont(fullIdTag);

        MeterValue[] trDatas = payload.getTransactionData();
        SampledValue charged = null;
        SampledValue endCharged = null;
        if (trDatas != null && trDatas.length > 0) {
            MeterValue trData = trDatas[0];
            SampledValue[] sampledValues = trData.getSampledValue();
            charged = sampledValues != null && sampledValues.length >= 1 ? sampledValues[0] : null;
            endCharged = sampledValues != null && sampledValues.length >= 2 ? sampledValues[1] : null;
        }
        // 이력 저장
        ZonedDateTime startTranDttm = tran.getKey().getTranStartDttm();
        ZonedDateTime stopTranDttm = payload.getTimestamp();

        OperRechgHist hist = new OperRechgHist();
        OperRechgHist.Key key = OperRechgHist.Key.builder()
                .rechgstID(info.getRechgstId())
                .rechgrID(info.getRechgrId())
                .corpID(master.getKey().getCorpID())
                .cnnctrID(tran.getCnnctrId())
                .rechgStartDttm(startTranDttm)
                .build();
        hist.setKey(key);
        hist.setRechgEndDttm(ServerConfig.timeOf(stopTranDttm));
        hist.setUserTypeCd(userType);
        hist.setUserNo(null);
        if(userType == UserType.C)
            hist.setUpcDivCd(UpcDivCode.C);
        else hist.setUpcDivCd(UpcDivCode.F);
        hist.setCertType(CertType.VHRNO);
        if (userType == UserType.C){
            hist.setUserNo(null);
            hist.setCertType(CertType.RFID);
        }
        if (userType == UserType.M)
            hist.setUserNo(tran.getUserNo());
        if (userType == UserType.N)
            hist.setCertType(CertType.CRCD);
        if (userType == UserType.K)
            hist.setCertType(CertType.RFID);

        hist.setRechgWh(charged != null ? Double.valueOf(charged.getValue()) : null);
        OperRechgngHist.Key amtKey = OperRechgngHist.Key.builder()
                .corpID(master.getKey().getCorpID())
                .rechgstID(info.getRechgstId())
                .rechgrID(info.getRechgrId())
                .cnnctrID(tran.getCnnctrId())
                .build();
        List<OperRechgngHist> amtTargets = operRechgngHistRepository.findAllForStopTransaction(amtKey,
                tran.getTranId());
        if (userType == UserType.N){
            OperStlmHist operStlmHist = null;
            //선결제 이력 조회
            operStlmHist = operStlmHistRepository.findFirstByKey_StlmStatusAndRechgstIdAndRechgrIdAndCnnctrIdAndTrnIdOrderByKey_StlmReqDttmDesc("0210", master.getKey().getRechgstID(), master.getKey().getRechgrID(), tran.getCnnctrId() , payload.getTransactionId()).orElse(null);
            if (operStlmHist == null) {
                hist.setRechgAmt((double) OperRechgngHist.totalRechgAmt(amtTargets));
            } else {
                int firstSettingAmount = operStlmHist.getTAmt();
                int currentChargingAmount = OperRechgngHist.totalRechgAmt(amtTargets).intValue();
                if(firstSettingAmount <= currentChargingAmount)
                    hist.setRechgAmt((double) firstSettingAmount);
                else
                    hist.setRechgAmt((double) OperRechgngHist.totalRechgAmt(amtTargets));
            }
        }else if(userType == UserType.M){
            TbPaymentDetails tbPaymentDetails = null;
            tbPaymentDetails = tbPaymentDetailsRepository.findFirstByChargeBoxIdAndChargePointIdAndConnectorIdAndTransactionIdOrderByCreatedAtDesc(master.getKey().getRechgstID(), master.getKey().getRechgrID(), tran.getCnnctrId() , payload.getTransactionId()).orElse(null);
            if (tbPaymentDetails != null){
                int firstSettingAmount = Integer.parseInt(tbPaymentDetails.getPaymentAmount());
                int currentChargingAmount = OperRechgngHist.totalRechgAmt(amtTargets).intValue();
                if(firstSettingAmount <= currentChargingAmount)
                    hist.setRechgAmt((double) firstSettingAmount);  // 선결제금액이 실충전금액보다 작으면 선결제금액으로 이력 적재
                else
                    hist.setRechgAmt((double) OperRechgngHist.totalRechgAmt(amtTargets));
            }else{
                hist.setRechgAmt((double) OperRechgngHist.totalRechgAmt(amtTargets));
            }
        }
        else{
            hist.setRechgAmt((double) OperRechgngHist.totalRechgAmt(amtTargets)); //충전금액
        }      
        hist.setPrchsAmt(OperRechgngHist.totalPrchsAmt(amtTargets));
        hist.setTrnId(payload.getTransactionId());
        hist.setIdtag(fullIdTag);
        hist.setTotWh((double) (payload.getMeterStop() / 1000.0));
        hist.setStopCode(payload.getReason());
        hist.setRechgHr("" + TimeUnit.SECONDS
                .toSeconds(Duration.between(hist.getKey().getRechgStartDttm(), hist.getRechgEndDttm()).getSeconds()));
        hist.setUuid(info.getMsgId());
        hist.setRechgStopStatus(payload.getReason());
        hist.setBtrRm(endCharged != null ? Float.valueOf(endCharged.getValue()) : null);
        hist.setRegUserNo(info.getRechgstId() + info.getRechgrId() + tran.getCnnctrId());
        hist.setPrcsUserNo(hist.getRegUserNo());
        hist.setRegDttm(ServerConfig.now());
        hist.setPrcsDttm(hist.getRegDttm());
        info.addHandlerProgressInfo("이력 저장[oper_rechg_hist]", hist);
        operRechgHistRepository.save(hist);
        String certifyKey = handlerUtility.getCertKeyDictionary().get(master.getKey().getRechgstID() + master.getKey().getRechgrID() + tran.getCnnctrId());
        // h_charge_start 이력적재
        HChargeStart mogChargeStart = new HChargeStart(); // HChargeStart DTO 객체생성
        mogChargeStart.setApplyUnitPriceType(2); // 충전단가구분
        mogChargeStart.setAskAmount(0); // 충전요청금액 - 확인필요
        mogChargeStart.setAskType(0); // 충전결제구분 - 확인필요
        mogChargeStart.setBatteryStatus(0); // 배터리상태 - 확인필요
        mogChargeStart.setBmsSwVersion(""); // 배터리매니지시스템 sw 버전 - 확인필요
        mogChargeStart.setCertifyKey(certifyKey); // 인증키
        mogChargeStart.setChargePointType(3); // 충전건타입 - 확인필요
        mogChargeStart.setChargerId(Integer.parseInt(info.getRechgrId())); // 충전기아이디
        mogChargeStart.setChargerType(handlerUtility.getChargetType()); // 충전기타입 - 확인필요
        mogChargeStart.setCreatedAt(ServerConfig.now()); // 생성시간
        mogChargeStart.setCurrentBatteryCapacity(0); // 현재 배터리 용량 - 확인필요
        mogChargeStart.setCurrentBatteryVoltage(0); // 현재 배터리 전압 - 확인필요
        mogChargeStart.setOutletId(Integer.parseInt(tran.getCnnctrId())); // 충전건 아이디
        mogChargeStart.setPaymentMethod(0); // 지불방법 - 확인필요
        mogChargeStart.setPossibleAmount(0); // 충전가능금액 - 확인필요
        mogChargeStart.setReserved("0000"); // 남는 데이터 [크기? 길이?] 남겨두기
        mogChargeStart.setSelectedAmount(0); // 선택한결제금액 - 확인필요
        mogChargeStart.setStationCode(info.getRechgstId()); // 충전소아이디
        mogChargeStart.setTotalBatteryCapacity(0); // 총배터리 용량
        mogChargeStart.setUpdatedAt(ServerConfig.now()); // 업데이트시간
        mogChargeStart.setVehicleSoc(0); // 차량soc
        info.addHandlerProgressInfo("이력 저장[h_charge_start]", mogChargeStart);
        hChargeStartRepository.save(mogChargeStart);

        // h_charge_complete 이력적재
        HChargeComplete mogChargeHist = new HChargeComplete(); // HChargeComplete DTO 객체생성
        mogChargeHist.setApplyUnitPriceType(2); // 승인충전단가 - 확인필요
        mogChargeHist.setCertifyKey(certifyKey); // 인증키
        mogChargeHist.setChargeDiscargeAmount(charged != null ? Float.parseFloat(charged.getValue()) : 0.0f); // 충전량
        mogChargeHist.setChargeDischargeFare(hist.getRechgAmt()); // 선결제금액 = 충전설정금액        
        mogChargeHist.setChargeEndTime(ServerConfig.timeOf(stopTranDttm)); // 충전종료시간

        // 1. Reason 문자열 추출
        String input = payload.getReason(); // 예: "Local" 또는 "Other(190)"
        String reason;
        Integer errorCode = null;

        // 2. 괄호가 있으면 분리 Reason과 ErrorCode ex) "Other(190)" -> "Other", 190
        if (input.contains("(") && input.contains(")")) {
            int openIdx = input.indexOf('(');
            int closeIdx = input.indexOf(')');

            reason = input.substring(0, openIdx).trim();
            String codePart = input.substring(openIdx + 1, closeIdx).trim();
            if (!codePart.isEmpty()) {
                errorCode = Integer.parseInt(codePart);
            }
        } else {
            reason = input.trim();
        }

        // 3. ChargeFinishType  매핑 시도
        ChargeFinishType  finishType = ChargeFinishType .fromReason(reason);
        if (finishType != null) {
            MeterValue[] trDataForFinish = info.getPayload().getTransactionData();
            SampledValue[] svForFinish = (trDataForFinish != null && trDataForFinish.length > 0) ? trDataForFinish[0].getSampledValue() : null;
            String socValue = (svForFinish != null && svForFinish.length > 1) ? svForFinish[1].getValue() : null;
            if("100".equals(socValue)){
                mogChargeHist.setChargeFinishType(12); // CHARGE_FINISH_TYPE_ENERGYLIMITREACHED : 완충
            }else if(finishType.getCode() == 16 && mogChargeHist.getChargeDiscargeAmount() == 0.0f ){  // CHARGE_FINISH_TYPE_LOCAL : 충전 성공(사용자 종료 일 때) SOC 사용량 0
                mogChargeHist.setChargeFinishType(19); // CHARGE_FINISH_TYPE_OTHER : 충전 실패(충전량 0)
            }else{
                mogChargeHist.setChargeFinishType(finishType.getCode());
            }
        } else {
            log.warn("Unknown charge finish reason: {}", reason);
        }

        // 4. errorCode 설정 (있는 경우만)
        if (errorCode != null) {
            mogChargeHist.setErrorCode(errorCode);
        }

        mogChargeHist.setChargeStartTime(startTranDttm); // 충전시작시간
        mogChargeHist.setChargeTime(Integer.parseInt("" + TimeUnit.SECONDS
                .toSeconds(Duration.between(hist.getKey().getRechgStartDttm(), hist.getRechgEndDttm()).getSeconds()))); // 충전시간(초)
        mogChargeHist.setChargerId(Integer.parseInt(info.getRechgrId())); // 충전기아이디
        mogChargeHist.setChargerType(handlerUtility.getChargetType()); // 충전기타입
        mogChargeHist.setCreatedAt(ServerConfig.now()); // 생성시간
        mogChargeHist.setDiscountRate(0); // TODO: 할인률
        mogChargeHist.setEndAtUnitPrice(0); // TODO: 종료후 충전단가
        mogChargeHist.setIsSendMe(0); // 환경부 전송여부
        mogChargeHist.setOutletId(Integer.parseInt(tran.getCnnctrId())); // 충전건아이디
        int reducedChargeFare = OperRechgngHist.totalRechgAmt(amtTargets).intValue();
        mogChargeHist.setReducedChargeFare(reducedChargeFare); //
        mogChargeHist.setReserved("0000"); // 남는 데이터 [크기? 길이?] 남겨두기
        mogChargeHist.setRestapiRequestReturn(0); // TODO: restapi 응답결과(0: 요청실패, 1: 요청성공, 2: 처리 완료) - 어떤 항목인지 확인필요
        mogChargeHist.setRestapiResponseData(""); // TODO: restapi 응답코드 - 확인필요
        mogChargeHist.setStartedAtUnitPrice(0); // TODO: 시작충전단가
        mogChargeHist.setStationCode(info.getRechgstId()); // 충전소코드
        mogChargeHist.setUpdatedAt(ServerConfig.now()); // 업데이트시간
        /// 맴버십(모바일) 회원일 경우 IdTag(TokenID) -> Email,Phone로 변경하여 저장
        String tempIdTag = idTag;
        if (userType == UserType.M){
            TbUsers tbUsers = tbUsersRepository.findByTokenId(tempIdTag);
            if(tbUsers != null && !tbUsers.getEmail().isBlank()){
                /// 회원 정보에 email 정보가 있다면
                tempIdTag = tbUsers.getEmail();
            }else if(tbUsers != null && tbUsers.getEmail().isBlank()){
                /// 회원 정보에 email 정보가 없다면 phone 정보로 (Apple)
                tempIdTag = tbUsers.getPhone();
            }
        }
        mogChargeHist.setCardNumber(tempIdTag);
        mogChargeHist.setTransactionId(payload.getTransactionId());
        info.addHandlerProgressInfo("이력 저장[h_charge_complete]", mogChargeHist);
        hChargeCompleteRepository.save(mogChargeHist);

        ///  1.충전 관련 이력 적제 (끝)
        ///=========================================================================================================================================================


        ///=========================================================================================================================================================
        /// 2. 충전 정산 처리

        boolean isNuro = nuroService.isNuro(info, info.getRechgstId());

        TbPaymentApprove tbPaymentApprove = tbPaymentApproveRepository
                .findFirstByChargeBoxIdAndChargePointIdAndConnectorIdAndTransactionIdOrderByPayDateDescPayTimeDesc(info.getRechgstId(),
                        info.getRechgrId(), tran.getCnnctrId(), payload.getTransactionId())
                .orElse(null);

        if (userType == UserType.C) {
            /// 해당사항 없음
        }
        else if (userType == UserType.M) {

            /// (3) M - 뉴로모빌리티 회원결제(후불결제)
            if(isNuro){
                if(tbPaymentApprove != null){
                    info.addHandleAdditionalInfo("후불결제 API 호출 에러 : ", "중복결제 시도 감지, 이미 결제 승인된 내역이 존재합니다.\n" + tbPaymentApprove);
                }else{
                    executePostpaidTransaction(info, tran, payload, mogChargeHist, "payment", idTag, null);
                }

            }
            /// (4) M - 모던보이 회원결제(부분취소)
            else {
                if (tbPaymentApprove != null) {
                    // RestTemplate 객체 생성
                    RestTemplate restTemplate = new RestTemplate();
                    Double price = Double.parseDouble(tbPaymentApprove.getPrice()); //결제금액
                    Double chargingAmount = Math.floor(mogChargeHist.getChargeDischargeFare()); //충전금액
                    Double cancelPrice = price - chargingAmount; //부분취소금액
                    int cancelPriceInteger = (int) Math.floor(cancelPrice);
                    // 요청 바디 생성
                    Map<String, Object> requestBody = new HashMap<>();
                    requestBody.put("cancelPrice", Integer.toString(cancelPriceInteger));
                    requestBody.put("tokenId", tbPaymentApprove.getTokenId());
                    requestBody.put("chargeBox", info.getRechgstId());
                    requestBody.put("chargePoint", info.getRechgrId());
                    requestBody.put("connectorId", tran.getCnnctrId());
                    requestBody.put("transactionId", payload.getTransactionId());
                    requestBody.put("ChargingAmount", chargingAmount);
                    // 요청 헤더 생성
                    HttpHeaders headers = new HttpHeaders();
                    headers.setContentType(MediaType.APPLICATION_JSON);
                    headers.add("Authorization", "1234qwer");
                    // 요청 객체 생성
                    HttpEntity<Map<String, Object>> repayRequestEntity = new HttpEntity<>(requestBody, headers);
                    // 호출할 API의 URL 생성

                    String repayUrl;
                    if (port == 10002) {  // TEST 10002 포트 서버일 경우
                        repayUrl = "http://restapi.moderntec.kr:8089/v1/card-cancel-repay/";
                    } else {
                        repayUrl = "https://restapi.moderntec.kr/v1/card-cancel-repay/";
                    }

                    //  String repayUrl = "http://localhost:8080/v1/card-cancel-repay/";

                    // POST 요청 보내기
                    try {
                        // 관제호출 처리
                        String csmsResponse = restTemplate.postForObject(repayUrl, repayRequestEntity, String.class);

                        info.addHandleAdditionalInfo("부분취소 API 호출 응답:", csmsResponse);
                        TbCarStatus tbCarStatus = tbCarStatusRepository.findByChargeBoxIdAndChargePointIdAndConnectorId(info.getRechgstId(), info.getRechgrId(), tran.getCnnctrId()).orElse(null);
                        if (tbCarStatus != null) {
                            info.addHandleAdditionalInfo("[tb_car_status] Before", tbCarStatus);

                            tbCarStatus.setCarStatus("부분취소성공");
                            tbCarStatus.setChargeBoxId(null);
                            tbCarStatus.setChargePointId(null);
                            tbCarStatus.setConnectorId(null);
                            tbCarStatus.setTransactionId(null);
                            tbCarStatusRepository.save(tbCarStatus);

                            info.addHandleAdditionalInfo("[tb_car_status] After", tbCarStatus);
                        } else {
                            info.addHandleAdditionalInfo("[tb_car_status]", "null");
                        }
                    } catch (Exception e) {
                        info.addHandleAdditionalInfo("부분취소 API 호출 에러 : ", e.toString());
                    }
                } else {
                    info.addHandleAdditionalInfo("부분취소 API 호출 에러 : ", "결제 승인 내역이 존재하지 않습니다. 부분취소를 진행할 수 없습니다.");
                }
            }
        }
        else if (userType == UserType.N) {
            ///  해당사항 없음
        }
        else if (userType == UserType.K) {

            // tb_membership_card 테이블에 카드 넘버와 카드 status가 1(등록된) 경우에 해당 row에 token_id를 반환
            TbMembershipCard tbMembershipCard = tbMembershipCardRepository.findFirstByCardNumberAndCardStatus(idTag, "1")
                    .orElse(null);

            ///  (1) K - 회원카드(뉴로) - 신용카드 결제(후불결제)
            // tbMembershipCard가 null이 아니고, tokenId가 존재하는 경우 -> 등록된 신용카드로 후불결제 진행
            if(tbMembershipCard != null && !tbMembershipCard.getTokenId().isEmpty()) {
                if(tbPaymentApprove != null){
                    info.addHandleAdditionalInfo("후불결제 API 호출 에러 : ", "중복결제 시도 감지, 이미 결제 승인된 내역이 존재합니다.\n" + tbPaymentApprove);
                }else if(!isNuro) {
                    info.addHandleAdditionalInfo("후불결제 API 호출 에러 : ", "뉴로모빌리티 충전소가 아니기 때문에 후불결제를 진행할 수 없습니다.");
                }else{
                    executePostpaidTransaction(info, tran, payload, mogChargeHist, "payment", tbMembershipCard.getTokenId(), null);
                }
            }
            /// (2) K - 타사 회원카드(로밍) - 환경부 충전 이력 전송
            else {
                // emsid 존재 = 타사 회원카드 로밍충전 -> 환경부 충전이력 전송
                ChargeStation chargeStation = chargeStationRepository.findByStationId(master.getKey().getRechgstID()).orElse(null);

                if(chargeStation != null && chargeStation.getEmSID() != null && !chargeStation.getEmSID().isBlank()){
                    TbUserAuth tbUserAuth = tbUserAuthRepository.findByUserCardNo(idTag).orElse(null);
                    MeChargerHistoryDto meChargerHistoryDto = new MeChargerHistoryDto();
                    meChargerHistoryDto.setNo(idTag);
                    meChargerHistoryDto.setSid(chargeStation.getEmSID());
                    meChargerHistoryDto.setCid(master.getKey().getRechgrID());
                    if(tbUserAuth != null){
                        meChargerHistoryDto.setTbid(tbUserAuth.getBusinessId()); //회원카드 소속기관 ID
                    }
                    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
                    meChargerHistoryDto.setTsdt(startTranDttm.format(dtf));
                    meChargerHistoryDto.setTedt(stopTranDttm.format(dtf));
                    meChargerHistoryDto.setBtid(certifyKey);
                    double chargeWh = Double.parseDouble(Objects.requireNonNull(charged).getValue()) * 1000; // kWh -> Wh
                    int intChargeWh = (int) chargeWh;
                    String strChargeWh = String.valueOf(intChargeWh);
                    meChargerHistoryDto.setPow(strChargeWh);
                    int chargeAmount = (int) mogChargeHist.getChargeDischargeFare();
                    String strChargeAmt = String.valueOf(chargeAmount);
                    meChargerHistoryDto.setMon(strChargeAmt);
                    try {
                        info.addHandleAdditionalInfo("환경부 충전이력 API 전송결과 : ", meRestApiClient.sendTrade(meChargerHistoryDto));
                    }
                    catch(Exception e) {
                        info.addHandleAdditionalInfo("환경부 충전이력 API 전송실패 : ", e.toString());
                    }
                } else {
                    info.addHandleAdditionalInfo("환경부 충전이력 API 전송실패 : ", "충전소 정보가 존재하지 않거나, emSID가 존재하지 않습니다. 충전이력 전송 대상이 아닙니다.");
                }
            }
        }

        /// 2. 충전 정산 처리 (끝)
        ///=========================================================================================================================================================


        ///=========================================================================================================================================================
        /// 3. 충전 상태 업데이트 및 웹소켓 메시지 전송

        OperRechgrStatus operRechgrStatus = operRechgrStatusRepository.findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrIdAndKey_CnnctrIdOrderByRegDttmDesc(master.getKey().getCorpID(), master.getKey().getRechgstID(), master.getKey().getRechgrID(), tran.getCnnctrId()).orElse(null);
        if(operRechgrStatus != null){
            operRechgrStatus.setCertKey(null);
            operRechgrStatusRepository.save(operRechgrStatus);
        }
        // 충전 완료된 시점에서 CertifyKey 삭제
        handlerUtility.getCertKeyDictionary().remove(master.getKey().getRechgstID() + master.getKey().getRechgrID() + tran.getCnnctrId());

        // 웹소켓으로 전송할 메세지 추가
        StopTransactionConfirmation conf = new StopTransactionConfirmation();
        conf.setIdTagInfo(IdTagInfo.builder()
                .expiryDate(null)
                .status(AuthorizationStatus.Accepted)
                .parentIdTag(hist.getIdtag())
                .build());
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());

        /// 3. 충전 상태 업데이트 및 웹소켓 메시지 전송 (끝)
        ///=========================================================================================================================================================
    }

    private void executePostpaidTransaction(ReqHandleInfo<StopTransactionRequest> info, StarttrTR tran, StopTransactionRequest payload, HChargeComplete mogChargeHist, String endPoint, String tokenId, String billingKey) {
        // RestTemplate 객체 생성
        RestTemplate restTemplate = new RestTemplate();
        // 요청 바디 생성
        Map<String, Object> requestBody = new HashMap<>();
        double chargingAmount = Math.floor(mogChargeHist.getChargeDischargeFare()); //충전금액
        int chargeAmountInteger = (int) Math.floor(chargingAmount);
        if(tokenId != null) {
            requestBody.put("tokenId", tokenId);
        }
        if(endPoint.equals("repay")) {
            requestBody.put("billkey", billingKey);
        }

        requestBody.put("chargeBox", info.getRechgstId());
        requestBody.put("chargePoint", info.getRechgrId());
        requestBody.put("connectorId", tran.getCnnctrId());
        requestBody.put("transactionId", payload.getTransactionId());
        requestBody.put("price", chargeAmountInteger);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "1234qwer");
        // 요청 객체 생성
        HttpEntity<Map<String, Object>> paymentRequestEntity = new HttpEntity<>(requestBody, headers);
        // 호출할 API의 URL 생성

        String paymentUrl;
        if(port == 10002) {  // TEST 10002 포트 서버일 경우
            paymentUrl = "http://restapi.moderntec.kr:8089/v1/nuro/" + endPoint  + "/";
        }else{
            paymentUrl = "https://restapi.moderntec.kr/v1/nuro/" + endPoint  + "/";
        }

        try {
            // 관제호출 처리
            String csmsResponse = restTemplate.postForObject(paymentUrl, paymentRequestEntity, String.class);
            info.addHandleAdditionalInfo("후불결제 API 호출 응답:", csmsResponse);
        } catch (Exception e) {
            info.addHandleAdditionalInfo("후불결제 API 호출 에러 : ", e.toString());
        }
    }
}

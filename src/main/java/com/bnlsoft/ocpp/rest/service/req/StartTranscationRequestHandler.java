package com.bnlsoft.ocpp.rest.service.req;

import com.bnlsoft.ocpp.rest.mog_database.dto.*;
import com.bnlsoft.ocpp.rest.mog_database.repository.*;
import com.bnlsoft.ocpp.rest.service.NuroService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.mog_database.CertKeyGenerator;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatus;
import com.bnlsoft.ocpp.rest.ms_database.dto.StarttrTR;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsCertRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtStartHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperSeqRechgHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.StarttrTRRepository;
import com.bnlsoft.ocpp.rest.service.TransactionIdManager;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.req.common.HandlerUtility;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.StartTransactionConfirmation;
import com.ocpp.std.v16.req.StartTransactionRequest;
import com.ocpp.std.v16.type.AuthorizationStatus;
import com.ocpp.std.v16.type.IdTagInfo;
import com.ocpp.std.v16.type.UserType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class StartTranscationRequestHandler implements WebSocketInitiatedOcppReqHandler<StartTransactionRequest>
{
    private final CsmsCertRepository csmsCertRepository;
    private final StarttrTRRepository starttrTRRepository;
    private final TransactionIdManager transactionIdManager;
    private final OperRmtStartHistRepository operRmtStartHistRepository;
    private final OperSeqRechgHistRepository operSeqRechgHistRepository;
    private final OperRechgrStatusRepository operRechgrStatusRepository;
    private final HCertifyRepository hCertifyRepository;
    private final TbCarRepository tbCarRepository;
    private final TbRfidCardRepository tbRfidCardRepository;
    private final HandlerUtility handlerUtility;
    private final TbUsersRepository tbUsersRepository;
    private final TbMembershipCardRepository tbMembershipCardRepository;
    private final TbCarStatusRepository tbCarStatusRepository;
    private final NuroService nuroService;
    private CertKeyGenerator certKeyGenerator;

    @Value("${server.port}")
    private int port;
    
    @Override
    public Class<StartTransactionRequest> getPayloadType()
    {
        return StartTransactionRequest.class;
    }

    @Override
    public boolean isChargerMasterRequired(ReqHandleInfo<StartTransactionRequest> info)
    {
        return true;
    }

    private UserType getUserType(String idTag)
    {
        return UserType.idTagOf(idTag.substring(0,1));
    }

    private String getCertCont(String idTag)
    {
        return idTag.substring(1);
    }

    @Override
    public void handleMessage(ReqHandleInfo<StartTransactionRequest> info)
    {
        // 충전기 마스터 조회
        CsmsBoot master = info.getMaster();
        StartTransactionRequest payload = info.getPayloadInstance();
        TbRfidCard tbRfidCard = null; 
        TbCar tbCar = null;
        Integer tranId = transactionIdManager.getNextTransactionId(info.getRechgstId(), info.getRechgrId());
        certKeyGenerator = new CertKeyGenerator();
        String uniqDicKey = master.getKey().getRechgstID() + master.getKey().getRechgrID() + payload.getConnectorId();
        String uniqDicValue = certKeyGenerator.generateCertKeyString(30);
        
        try{
            handlerUtility.getCertKeyDictionary().put(uniqDicKey, uniqDicValue);
        }catch(Exception e){
            info.addHandlerProgressInfo("certifyKey",e.toString());
        }
        //인증마스터 조회
        if (StringUtils.hasText(payload.getIdTag())) {
            if (getUserType(payload.getIdTag()) == UserType.C) {
                tbRfidCard = tbRfidCardRepository.findByRfidNumberAndSid(getCertCont(payload.getIdTag()), master.getKey().getRechgstID()).orElse(null);
                if(tbRfidCard != null){
                    tbCar = tbCarRepository.findByRfidIdx(tbRfidCard.getRfidIdx()).orElse(null);
                }
            } 
            //다른 타입 예외처리 필요
        }
        Integer chargerId = Integer.parseInt(master.getKey().getRechgrID());
        String stationCode = master.getKey().getRechgstID();
        Integer outletId = Integer.parseInt(payload.getConnectorId());
        //인증키 저장을 위한 용도

        //StartTransaction 발생시 인증키 저장하는 이유는 해당 커넥터를 실제 충전시작시 확인할 수 있기때문임 현재 MOG 소켓서버 충전트랜잭션은 Certify_Key를 사용자 인증시 발급함.
            if(getUserType(payload.getIdTag()) != UserType.K){
                HCertify certifyTr = new HCertify();
                // idTag 타입 제거
                String idTag = getCertCont(payload.getIdTag());
                if (getUserType(payload.getIdTag()) == UserType.C) {
                    certifyTr.setCertType(0); // 인증타입
                    certifyTr.setCertDivier(24); //24 는 모던텍(법인)회원을 뜻함 
                    certifyTr.setCertOperatorBy(24);
                } else if (getUserType(payload.getIdTag()) == UserType.M) { //이력성테이블로 무조건 Accepted 처리됨.
                    /// 맴버십(모바일) 회원일 경우 IdTag(TokenID) -> Email,Phone로 변경하여 저장
                    TbUsers tbUsers = tbUsersRepository.findByTokenId(idTag);
                    if(tbUsers != null && !tbUsers.getEmail().isBlank()){
                        /// 회원 정보에 email 정보가 있다면
                        idTag = tbUsers.getEmail();
                    }else if(tbUsers != null && tbUsers.getEmail().isBlank()){
                        /// 회원 정보에 email 정보가 없다면 phone 정보로 (Apple)
                        idTag = tbUsers.getPhone();
                    }
                    certifyTr.setCertType(5); // (맴버십) 모바일 회원
                    certifyTr.setCertDivier(24); //24 은 회원을 뜻함
                    certifyTr.setCertOperatorBy(24); //24 는 모던텍(법인)회원을 뜻함
                } else if (getUserType(payload.getIdTag()) == UserType.N) { //이력성테이블로 무조건 Accepted 처리됨.
                    certifyTr.setCertType(3); // 비회원, 신용카드
                    certifyTr.setCertDivier(0); //24 는 모던텍(법인)회원을 뜻함 
                    certifyTr.setCertOperatorBy(0);
                }
                certifyTr.setCertNum(idTag); // 인증번호
                certifyTr.setCertResult(1); // 인증결과
                certifyTr.setChargerId(chargerId); // 충전기아이디
                certifyTr.setChargerType(handlerUtility.getChargetType()); // 충전기타입
                certifyTr.setReceivedAt(ServerConfig.now());
                certifyTr.setRoamingData("");
                certifyTr.setRoamingReturn(0);
                certifyTr.setStationCode(master.getKey().getRechgstID());
                certifyTr.setReturnCertKey(uniqDicValue);    
                certifyTr.setOutletId(outletId);
                certifyTr.setPassword("");
            
                info.addHandlerProgressInfo("StartTr시 인증 이력 저장[h_certify]", certifyTr);
                hCertifyRepository.save(certifyTr);
            }else{
                HCertify hCertify = hCertifyRepository.findFirstByChargerIdAndStationCodeAndOutletIdOrderByIdDesc(chargerId, stationCode, outletId).orElse(null);
                hCertify.setReturnCertKey(uniqDicValue);
                hCertifyRepository.save(hCertify);
            }
        OperRechgrStatus operRechgrStatus = operRechgrStatusRepository.findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrIdAndKey_CnnctrIdOrderByRegDttmDesc(master.getKey().getCorpID(), master.getKey().getRechgstID(), master.getKey().getRechgrID(), payload.getConnectorId()).orElse(null);
        if(operRechgrStatus != null){
            operRechgrStatus.setCertKey(uniqDicValue);
            operRechgrStatusRepository.save(operRechgrStatus);
        }


        /// Nuro 충전소일 경우 tb_car_status 테이블에 충전기 상태 업데이트
        if(port == 10002 || port == 10009) {  // TEST(10002) or NURO(10009) 포트 서버일 경우
            info.addHandlerProgressInfo("port check pass: {}", port);
            try{
                // 1. Nuro 충전소 확인
                boolean isNuro = nuroService.isNuro(info, info.getRechgstId());
                if(isNuro) {

                    // 2. TokenID 변수 선언
                    String tokenId = null;

                    // 2-1. M 타입일 경우 (IDTag == TokenID)
                    if(getUserType(payload.getIdTag()) == UserType.M) {
                        tokenId = getCertCont(payload.getIdTag());
                    }
                    // 2-2. K 타입일 경우 (IDTag == CardNumber -> TokenID)
                    else if(getUserType(payload.getIdTag()) == UserType.K) {

                        // 2-2-1. CardNumber로 tb_membership_card 테이블 조회
                        TbMembershipCard tbMembershipCard = tbMembershipCardRepository.findByCardNumber(getCertCont(payload.getIdTag()));

                        // 2-2-2. CardNumber로 조회된 TokenID가 있을 경우 tokenId 변수에 세팅
                        if(tbMembershipCard != null && tbMembershipCard.getTokenId() != null) {
                            tokenId = tbMembershipCard.getTokenId();
                        }
                    }

                    // 3. tb_car_status 충전기 데이터 기준으로 조회
                    TbCarStatus tbCarStatus = tbCarStatusRepository.findByChargeBoxIdAndChargePointIdAndConnectorId(info.getRechgstId(), info.getRechgrId(), payload.getConnectorId()).orElse(null);

                    // 4. TokenID가 null일 경우 == 타사 회원카드(로밍)
                    if(tokenId == null) {

                        if(tbCarStatus != null) {
                            // 4-1. 중복된 tb_car_status 테이블의 데이터 삭제 (꼬임방지)
                            tbCarStatusRepository.delete(tbCarStatus);
                            info.addHandlerProgressInfo("뉴로 회원 충전 상태 삭제[tb_car_status](타사 회원카드)", tbCarStatus);
                        }

                    } else {
                        // 5. 뉴로 회원의 경우 (중복된 tb_car_status 테이블의 데이터 정리)
                        if(tbCarStatus != null && !tbCarStatus.getTokenId().equals(tokenId)) {
                            // 5-1. 충전하고자 하는 사용자의 TokenID와 tb_car_status 테이블의 TokenID가 다를 경우 데이터 삭제 (꼬임방지)
                            tbCarStatusRepository.delete(tbCarStatus);
                            info.addHandlerProgressInfo("뉴로 회원 충전 상태 삭제[tb_car_status](뉴로 회원카드)", tbCarStatus);

                            // 5-2. tb_car_status 사용자 데이터 기준으로 조회
                            tbCarStatus = tbCarStatusRepository.findByTokenId(tokenId).orElse(null);
                        }

                        // 6. tb_car_status 데이터가 없을 경우 신규 생성
                        if(tbCarStatus == null) {
                            tbCarStatus = new TbCarStatus();
                            tbCarStatus.setTokenId(tokenId);
                        }

                        tbCarStatus.setCarStatus("충전중");
                        tbCarStatus.setChargeBoxId(info.getRechgstId());
                        tbCarStatus.setChargePointId(info.getRechgrId());
                        tbCarStatus.setConnectorId(payload.getConnectorId());
                        tbCarStatus.setTransactionId(tranId);

                        // 7. tb_car_status 데이터 저장
                        tbCarStatusRepository.save(tbCarStatus);
                        info.addHandlerProgressInfo("뉴로 회원 충전 상태 갱신[tb_car_status]",tbCarStatus);
                    }
                }
            }catch (Exception e){
                info.addHandlerProgressInfo("뉴로 회원 충전 상태 갱신[tb_car_status]",e.getMessage());
            }
        }


        // 이력 저장
        StarttrTR tr = new StarttrTR();
        StarttrTR.Key key = StarttrTR.Key.builder()
                .tranStartDttm(payload.getTimestamp() == null ? ServerConfig.now() : ServerConfig.timeOf(payload.getTimestamp()))
                .uuid(info.getMsgId())
                .build();
        tr.setKey(key);
        tr.setCorpId(master.getKey().getCorpID());
        tr.setRechgstID(info.getRechgstId());
        tr.setRechgrID(info.getRechgrId());
        tr.setCnnctrId(payload.getConnectorId());
        tr.setIdtag(payload.getIdTag());
        tr.setMeterStart(payload.getMeterStart());
        tr.setReservationId(payload.getReservationId());
        tr.setTranId(tranId);
        tr.setRegDttm(ServerConfig.now());
        tr.setUserNo(null);
        if(getUserType(payload.getIdTag()) == UserType.C)
            tr.setUserNo(null); //LS용이므로 수정필요
        if(getUserType(payload.getIdTag()) == UserType.M)            
            tr.setUserNo(null); // LS용이므로 수정필요
        starttrTRRepository.save(tr);
        info.addHandlerProgressInfo("이력 저장[tb_starttr_tr]",tr);


        
        StartTransactionConfirmation conf = new StartTransactionConfirmation();
        if(getUserType(payload.getIdTag()) == UserType.C){
            conf.setIdTagInfo(IdTagInfo.builder()
                .expiryDate(null)
                .status(tbCar != null ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid)
                .parentIdTag(tbCar != null ? tbCar.getCarNumber() : null)
                .build());
        }else{
            conf.setIdTagInfo(IdTagInfo.builder()
                .expiryDate(null)
                .status(AuthorizationStatus.Accepted)
                .parentIdTag(payload.getIdTag())
                .build());
        }
        
        conf.setTransactionId(tr.getTranId());
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

}

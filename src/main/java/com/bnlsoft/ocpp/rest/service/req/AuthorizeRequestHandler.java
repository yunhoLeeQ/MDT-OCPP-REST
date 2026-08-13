package com.bnlsoft.ocpp.rest.service.req;

import java.util.Optional;

import com.bnlsoft.ocpp.rest.me_rest_api.service.MeRestApiClient;
import com.bnlsoft.ocpp.rest.mog_database.dto.*;
import com.bnlsoft.ocpp.rest.mog_database.repository.*;
import com.bnlsoft.ocpp.rest.service.NuroService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.mog_database.CertKeyGenerator;
import com.bnlsoft.ocpp.rest.mog_database.dto.domain.BusinessId;
import com.bnlsoft.ocpp.rest.ms_database.dto.AuthTR;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsCert;
import com.bnlsoft.ocpp.rest.ms_database.repository.AuthTRRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsCertRepository;
import com.bnlsoft.ocpp.rest.service.TransactionIdManager;
import com.bnlsoft.ocpp.rest.service.WebSocketInitiatedOcppReqHandler;
import com.bnlsoft.ocpp.rest.service.req.common.HandlerUtility;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.conf.AuthorizeConfirmation;
import com.ocpp.std.v16.req.AuthorizeRequest;
import com.ocpp.std.v16.type.AuthorizationStatus;
import com.ocpp.std.v16.type.CertType;
import com.ocpp.std.v16.type.IdTagInfo;
import com.ocpp.std.v16.type.UserType;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthorizeRequestHandler implements WebSocketInitiatedOcppReqHandler<AuthorizeRequest> {
    private final CsmsCertRepository csmsCertRepository;
    private final TbCarRepository tbCarRepository;
    private final TbRfidCardRepository tbRfidCardRepository;
    private final AuthTRRepository authTRRepository;
    private final HCertifyRepository hCertifyRepository;
    private final TbUserAuthRepository tbUserAuthRepository;
    private final TbMembershipCardRepository tbMembershipCardRepository;
    private final TbPaymentStatusRepository tbPaymentStatusRepository;
    private final ChargeStationRepository chargeStationRepository;
    private final TbRoamingDateRepository tbroamingDateRepository;
    private final TbNuroUsersRepository tbNuroUsersRepository;
    private final TbUsersRepository tbUsersRepository;
    private final NuroService nuroService;
    private final TransactionIdManager transactionIdManager;
    private final HandlerUtility handlerUtility;
    private CertKeyGenerator certKeyGenerator;
    private String romingData = "";
    private int romingReturn = 3;
    private int certResult = 0;
    private String businessCode = "NONE";
    private int certOperatorBy = 0;

    @Override
    public Class<AuthorizeRequest> getPayloadType() {
        return AuthorizeRequest.class;
    }

    @Override
    public boolean isChargerMasterRequired(ReqHandleInfo<AuthorizeRequest> info) {
        return true;
    }

    private UserType getUserType(String idTag) {
        return UserType.idTagOf(idTag);
    }

    private String getCertCont(String idTag) {
        return idTag.substring(1);
    }

    @Override
    public void handleMessage(ReqHandleInfo<AuthorizeRequest> info) {
        romingReturn = 3;
        certResult = 0;
        romingData = "";
        businessCode = "NONE";
        certOperatorBy = 0;

        CsmsBoot master = info.getMaster();
        AuthorizeRequest payload = info.getPayloadInstance();
        CsmsCert cert = null;
        TbRfidCard tbRfidCard = null; 
        TbCar tbCar = null;
        certKeyGenerator = new CertKeyGenerator();
       

        if (StringUtils.hasText(payload.getIdTag())) {
            if (getUserType(payload.getIdTag()) == UserType.C) {
                //cert = csmsCertRepository.findByUserTypeCdAndCertCont(getUserType(payload.getIdTag()), getCertCont(payload.getIdTag())).orElse(null); LS관제 v_csms_cert 테이블 조회용으로 주석처리함.
                tbRfidCard = tbRfidCardRepository.findByRfidNumberAndSid(getCertCont(payload.getIdTag()), master.getKey().getRechgstID()).orElse(null);
                if(tbRfidCard != null){
                    cert = new CsmsCert();    
                    tbCar = tbCarRepository.findByRfidIdx(tbRfidCard.getRfidIdx()).orElse(null);
                }
            } else {
                cert = new CsmsCert();    
                info.addHandlerProgressInfo("인증마스터[v_csms_cert]", cert);
            }
        }

        boolean isSelectedKME = false;

        if (getUserType(payload.getIdTag()) == UserType.K){
            isSelectedKME = kmeLocalAuthorize(payload, info) || kmeGlobalAuthorize(payload, info);
            certOperatorBy = BusinessId.toBusinessCode(businessCode);
        }

        //certOperatorBy 는 카드발급 로밍운영사이다. 

        AuthTR tr = null;
        HCertify certifyTr = new HCertify();

        if (cert != null) {
                tr = new AuthTR();
                tr.setKey(AuthTR.Key.builder()
                        .corpID(master.getKey().getCorpID())
                        .rechgstID(master.getKey().getRechgstID())
                        .rechgrID(master.getKey().getRechgrID())
                        .regDttm(ServerConfig.now())
                        .build());
                tr.setUserTypeCd(getUserType(payload.getIdTag()));
                if (getUserType(payload.getIdTag()) == UserType.C) {
                    tr.setCertType(CertType.RFID);
                    certifyTr.setCertType(2); // 인증타입
                    tr.setAuthStatus(AuthorizationStatus.Accepted);
                } else if (getUserType(payload.getIdTag()) == UserType.M) {
                    tr.setCertType(CertType.VHRNO);
                    certifyTr.setCertType(0);
                    String tokenId = getCertCont(payload.getIdTag());
                    boolean isNuro = nuroService.isNuro(info, master.getKey().getRechgstID());
                    if (isNuro) {
                        // tb_users/tb_nuro_users의 token_id는 가입 방식에 따라 이메일/숫자/문자열 혼재.
                        // JOIN 쿼리로 token_id 직접 일치 또는 email 컬럼 일치 모두 처리
                        boolean isNuroUser = tbNuroUsersRepository.existsByTokenIdOrEmail(tokenId);
                        if (!isNuroUser) {
                            log.warn("뉴로 미등록 회원 Authorize 차단: tokenId={}, stationId={}", tokenId, master.getKey().getRechgstID());
                        }
                        tr.setAuthStatus(isNuroUser ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
                    } else {
                        TbUsers tbUsers = findTbUsers(tokenId);
                        if (tbUsers == null) {
                            log.warn("tb_users 미존재 회원 Authorize 차단: tokenId={}, stationId={}", tokenId, master.getKey().getRechgstID());
                            tr.setAuthStatus(AuthorizationStatus.Invalid);
                        } else {
                            tr.setAuthStatus(AuthorizationStatus.Accepted);
                        }
                    }
                } else if (getUserType(payload.getIdTag()) == UserType.N) { //이력성테이블로 무조건 Accepted 처리됨.
                    tr.setCertType(CertType.CRCD);
                    certifyTr.setCertType(3); // 비회원, 신용카드
                    tr.setAuthStatus(AuthorizationStatus.Accepted);
                } else if (getUserType(payload.getIdTag()) == UserType.K) {

                    // tb_membership_card 테이블에 카드 넘버와 카드 status가 1(등록된) 경우에 해당 row에 token_id를 반환
                    String tokenId = tbMembershipCardRepository.findFirstByCardNumberAndCardStatus(payload.getIdTag().substring(1), "1")
                            .map(TbMembershipCard::getTokenId)
                            .orElse(null);

                    // 조건문에 tb_membership_card 를 조회한 token_id가 (null || 빈 값)이 아닐 경우에 if문 통과
                    if(tokenId != null && !tokenId.isEmpty()) { //  K 이지만 모던텍 || 뉴로 회원카드일 경우 미결제 이력 조회
                        Integer paymentStatus = tbPaymentStatusRepository.findFirstByTokenIdOrderByCreatedAtDesc(tokenId)
                                .map(TbPaymentStatus::getStatus)
                                .orElse(1); // 미결제 이력이 없으면 기본값 1(결제완료)로 처리

                        if (paymentStatus == 1) {
                            tr.setAuthStatus(AuthorizationStatus.Accepted);
                        } else {
                            tr.setAuthStatus(AuthorizationStatus.Blocked); // 미결제 이력 존재시 Blocked 처리
                        }
                    } else {
                        // Plan SC: 로밍 협약(tb_member_roaming_date) 검증 — DT Authorize와 동일 기준 적용
                        if (romingReturn == 0) {
                            ChargeStation chargeStation = chargeStationRepository
                                    .findByStationId(master.getKey().getRechgstID()).orElse(null);
                            boolean hasRoamingAgreement = false;
                            if (chargeStation != null) {
                                hasRoamingAgreement = tbroamingDateRepository
                                        .findFirstByBusinessIdAndCompanyIdAndDate(
                                                businessCode, chargeStation.getCompanyID(), ServerConfig.now())
                                        .isPresent();
                            }
                            info.addHandlerProgressInfo("로밍 협약 검증[tb_member_roaming_date]",
                                    "businessCode=" + businessCode
                                    + ", companyId=" + (chargeStation != null ? chargeStation.getCompanyID() : "null")
                                    + ", result=" + hasRoamingAgreement);
                            tr.setAuthStatus(hasRoamingAgreement ? AuthorizationStatus.Accepted : AuthorizationStatus.Invalid);
                        } else {
                            tr.setAuthStatus(AuthorizationStatus.Invalid);
                        }
                    }
                    tr.setCertType(CertType.RFID);
                    certifyTr.setCertType(0); // 카드 태깅
                }
                tr.setExpiredDate(null);
                tr.setUuid(info.getMsgId());
                tr.setIdtag(getCertCont(payload.getIdTag()));
                tr.setUserNO(null);
        } else { //법인 차량 RFID가 null 일때
            tr = new AuthTR();
            tr.setKey(AuthTR.Key.builder()
                    .corpID(master.getKey().getCorpID())
                    .rechgstID(master.getKey().getRechgstID())
                    .rechgrID(master.getKey().getRechgrID())
                    .regDttm(ServerConfig.now())
                    .build());
            tr.setUserTypeCd(getUserType(payload.getIdTag()));
            tr.setCertType(CertType.RFID);
            tr.setExpiredDate(null);
            tr.setUuid(info.getMsgId());
            tr.setIdtag(payload.getIdTag());
            tr.setAuthStatus(AuthorizationStatus.Invalid);
            tr.setUserNO(null);
           
        }

        handlerUtility.setChargeType(master.getKey().getRechgrID(), master.getKey().getRechgstID());

        // if (getUserType(payload.getIdTag()) == UserType.K) { // 환경부일때
        //     if (romingReturn == 0 || romingReturn == 1) // 환경부 인증에 성공했을때
        //         certifyTr.setReturnCertKey(handlerUtility.getCertKeyDictionary().get(uniqDicKey));
        //     else // 환경부 인증에 실패했을때
        //         certifyTr.setReturnCertKey("");
        // } else { //환경부가 아닌 모든 경우
        //     certifyTr.setReturnCertKey(handlerUtility.getCertKeyDictionary().get(uniqDicKey));
        // }
        if(tr.getAuthStatus() == AuthorizationStatus.Invalid){
            certifyTr.setCertNum(getCertCont(payload.getIdTag())); // 인증번호
            certifyTr.setCertOperatorBy(certOperatorBy); // romingdata || tb_user_auth 테이블
            certifyTr.setCertResult(certResult); // 인증결과
            certifyTr.setChargerId(Integer.parseInt(master.getKey().getRechgrID())); // 충전기아이디
            certifyTr.setChargerType(handlerUtility.getChargetType()); // 충전기타입
            certifyTr.setReceivedAt(ServerConfig.now());
            certifyTr.setRoamingData(romingData);
            certifyTr.setRoamingReturn(romingReturn);
            certifyTr.setStationCode(master.getKey().getRechgstID());
    
    
            certifyTr.setCertDivier(certOperatorBy); // 왜 필요한지 전혀 모르겠음. 일단 인증기관과 동일하게 적재
            certifyTr.setOutletId(1);
            certifyTr.setPassword("");
            info.addHandlerProgressInfo("인증 실패 이력 저장[h_certify]", certifyTr);
            hCertifyRepository.save(certifyTr);
    
        }
       

        info.addHandlerProgressInfo("이력 저장[TB_AUTH_TR]", tr);
        authTRRepository.save(tr);


        IdTagInfo idTagInfo = new IdTagInfo();
        
        idTagInfo.setParentIdTag(getUserType(payload.getIdTag()) == UserType.C && tbCar != null ? tbCar.getCarNumber() : payload.getIdTag());
        idTagInfo.setStatus(tr.getAuthStatus());
        idTagInfo.setExpiryDate(null);
        AuthorizeConfirmation conf = new AuthorizeConfirmation();
        conf.setIdTagInfo(idTagInfo);
        info.addToCallResult(WebSocketRestRequest.builder().msgId(info.getMsgId()).payload(conf).build());
    }

    private TbUsers findTbUsers(String tokenId) {
        TbUsers tbUsers = tbUsersRepository.findByTokenId(tokenId);
        if (tbUsers == null && tokenId.contains("@")) {
            tbUsers = tbUsersRepository.findByEmail(tokenId);
        }
        return tbUsers;
    }

    private boolean kmeLocalAuthorize(AuthorizeRequest payload, ReqHandleInfo<AuthorizeRequest> info) {
        String param = getCertCont(payload.getIdTag());
        Optional<TbUserAuth> userAuthOptional = tbUserAuthRepository.findByUserCardNo(param); // 카드 번호로 Mog.tb_user_auth 테이블 조회
        businessCode = userAuthOptional.map(TbUserAuth::getBusinessId).orElse(""); // 인증 기관 코드 추출

        return userAuthOptional.map(userAuth -> {
            // 카드 정보는 있지만 비활성화 검증 : 비활성화일때 Y, 활성화일때 N
            if ("N".equals(userAuth.getCardStopStatus()) && userAuth.getUserCardNo() != null) { //카드 정보도 있고 활성화 상태일때
                certResult = 1;
                romingReturn = 0;
                return true;
            } else { // 카드 정보가 있지만 비활성화 상태일때
                romingReturn = 2;
                return false;
            }
        }).orElse(false); // Mog.tb_user_auth 테이블에 해당 카드 정보가 없을때 인증실패
    }

    private boolean kmeGlobalAuthorize(AuthorizeRequest payload, ReqHandleInfo<AuthorizeRequest> info) {
        String cardNo = getCertCont(payload.getIdTag());

        MeRestApiClient meRestApiClient = new MeRestApiClient();
        try {
            if (meRestApiClient.sendAuth(cardNo)) {
                info.addHandlerProgressInfo("환경부 회원카드 조회 성공[selectKmeCard]", cardNo);
                romingData = meRestApiClient.getRomingData();
                romingReturn = 1;
                certResult = 1;
                businessCode = meRestApiClient.getCertOperatorBy();
                return true;
            } else {
                certResult = 0;
                romingReturn = 2;
                info.addHandlerProgressInfo("환경부 회원카드 조회 실패[selectKmeCard]", cardNo);
                return false;
            }
        } catch (Exception e) {
            certResult = 0;
            romingReturn = 3;
            info.addHandlerProgressInfo("환경부 회원카드 조회 예외발생[selectKmeCard]", cardNo + "\n" + e.getMessage());
            return false;
        }
    }
}

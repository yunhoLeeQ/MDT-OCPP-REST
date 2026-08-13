package com.bnlsoft.ocpp.central.controller;

import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.bnlsoft.ocpp.central.vo.*;
import com.bnlsoft.ocpp.central.vo.type.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.mog_database.dto.TbCarStatus;
import com.bnlsoft.ocpp.rest.mog_database.repository.TbCarStatusRepository;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgModeHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatus;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperSeqRechgHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.domain.DataTransferStatus;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgModeHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgrStatusRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperSeqRechgHistRepository;
import com.bnlsoft.ocpp.rest.service.TransactionIdManager;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.req.DataTransferRequest;
import com.ocpp.std.v16.type.OcppAction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.PreDestroy;

@Slf4j
@RestController
@RequestMapping("/datatransfer/")
@RequiredArgsConstructor
public class CentralDataTransferController
{
    private static final ScheduledExecutorService DOCKING_STATUS_SCHEDULER =
            Executors.newScheduledThreadPool(4);
    private final WebSocketServerRestClient webSocketServerRestClient;
    private final OperRechgModeHistRepository operRechgModeHistRepository;
    private final CsmsBootRepository csmsBootRepository;
    private final TransactionIdManager transactionIdManager;
    private final OperSeqRechgHistRepository operSeqRechgHistRepository;
    private final TbCarStatusRepository tbCarStatusRepository;
    private final OperRechgrStatusRepository operRechgrStatusRepository;


    @PreDestroy
    void shutdownScheduler() {
        DOCKING_STATUS_SCHEDULER.shutdown();
    }

    @PostMapping("fullsocSet")
    public ResponseEntity<CentralDataTransferFullsocSetRemoteRequest> post(@RequestBody CentralDataTransferFullsocSetRemoteRequest reqBody)
    {
        log.info("\n[POST] /datatransfer/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(DataTransferFullsocSetModel data : reqBody.getPayload())
        {
            CsmsBoot master = csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(data.getRechgstId(), data.getRechgrId()).orElse(null);
            log.info("DATA[data] : " + ServerConfig.packPayload(data));
            // 이력저장

            DataTransferRequest ocppReq = new DataTransferRequest();
            ocppReq.setVendorId(master.getKey().getCorpID());
            ocppReq.setMessageId("fullsocSet");
            ocppReq.setData(ServerConfig.packPayload(data).toString());
            System.out.println(master.getKey().getCorpID()+ServerConfig.packPayload(data).toString());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.CentralSystemDataTransfer)
                    .rechgstId(data.getRechgstId())
                    .rechgrId(data.getRechgrId())
                    .msgId(UUID.randomUUID().toString())
                    .payload(ocppReq)
                    .build();

            webSocketServerRestClient.call(wsReqBody);
        }
        return ResponseEntity.ok(reqBody);
    }



    @PostMapping("changemode/")
    public ResponseEntity<CentralDataTransferChangemodeRemoteRequest> post(@RequestBody CentralDataTransferChangemodeRemoteRequest reqBody)
    {
        log.info("\n[POST] /datatransfer/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(DataTransferChangeModeModel data : reqBody.getPayload())
        {
            log.info("DATA[data] : " + ServerConfig.packPayload(data));

            // 이력저장
            OperRechgModeHist hist = new OperRechgModeHist();
            OperRechgModeHist.Key key = OperRechgModeHist.Key.builder()
                    .corpID(data.getCorpId())
                    .rechgstID(data.getRechgstId())
                    .rechgrID(data.getRechgrId())
                    .cnnctrId(data.getCnnctrId())
                    .rfltDttm(ServerConfig.timeOf(reqBody.getCntrlExcnDttm()))
                    .build();
            hist.setKey(key);
            hist.setRegUserNo(reqBody.getRegUserNo());
            hist.setRegDttm(ServerConfig.now());
            hist.setPrcsUserNo(reqBody.getRegUserNo());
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
            operRechgModeHistRepository.save(hist);
            log.info("이력 저장[oper_rechg_mode_hist] : " + ServerConfig.packPayload(hist));

            // WebSocket 서버 호출
            DataTransferRequest ocppReq = new DataTransferRequest();
            ocppReq.setVendorId(data.getCorpId());
            ocppReq.setMessageId("changemode.req");
            ocppReq.setData(ServerConfig.packPayload(data.toWebSocketRequeset()).toString());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.CentralSystemDataTransfer)
                    .rechgstId(data.getRechgstId())
                    .rechgrId(data.getRechgrId())
                    .msgId(hist.getUuid())
                    .payload(ocppReq)
                    .build();

            webSocketServerRestClient.call(wsReqBody);
            ResponseEntity<?> wsResponse = wsReqBody.getResponse();
            data.setUuid(hist.getUuid());
            data.setWsResponseCode(wsResponse.getStatusCode().toString());
            data.setWsResponseMessage(wsResponse.getBody());
        }

        return ResponseEntity.ok(reqBody);
    }

    @PostMapping("seqrechg/")
    public ResponseEntity<CentralDataTransferSeqRechgRemoteRequest> seqrechg(@RequestBody CentralDataTransferSeqRechgRemoteRequest reqBody)
    {
        log.info("[POST] /seqrechg/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(DataTransferSeqRechgModel payload : reqBody.getPayload())
        {
            // 충전기 마스터 조회
            CsmsBoot master = csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(payload.getRechgstId(), payload.getRechgrId()).orElse(null);
            log.info("충전기마스터[v_csms_boot] : " + ServerConfig.packPayload(master));
            if (master == null)
            {
                payload.setWsResponseCode(HttpStatus.BAD_REQUEST.value()+"");
                payload.setWsResponseMessage("충전기 마스터 정보를 찾을 수 없습니다. : " + payload.getRechgstId() + " + " + payload.getRechgrId());
                continue;
            }

            // 이력 저장 : oper_seq_rechg_hist
            OperSeqRechgHist.Key key = OperSeqRechgHist.Key.builder()
                    .cntrlExcnDttm(ServerConfig.timeOf(reqBody.getCntrlExcnDttm()))
                    .regUserNo(reqBody.getRegUserNo())
                    .corpId(master.getKey().getCorpID())
                    .rechgstId(payload.getRechgstId())
                    .rechgrId(payload.getRechgrId())
                    .cnnctrId("" + payload.getCnnctrId())
                    .build();
            OperSeqRechgHist hist = new OperSeqRechgHist();
            int trnId = transactionIdManager.getNextTransactionId(payload.getRechgstId(), payload.getRechgrId(), payload.getCnnctrId().toString());
            String uuid = UUID.randomUUID().toString();
            hist.setKey(key);
            hist.setIdTag(payload.getIdTag());
            hist.setUuid(uuid);

            // WebSocket 서버 호출
            DataTransferRequest ocppReq = new DataTransferRequest();
            ocppReq.setVendorId(master.getKey().getCorpID());
            ocppReq.setMessageId("seqrechg");
            ocppReq.setData(ServerConfig.packPayload(payload.toWebSocketRequeset()).toString());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.CentralSystemDataTransfer)
                    .rechgstId(payload.getRechgstId())
                    .rechgrId(payload.getRechgrId())
                    .msgId(hist.getUuid())
                    .payload(ocppReq)
                    .build();
            webSocketServerRestClient.call(wsReqBody);
            ResponseEntity<?> wsResponse = wsReqBody.getResponse();
            payload.setWsResponseCode(wsResponse.getStatusCode().toString());
            payload.setWsResponseMessage(wsResponse.getBody());
            payload.setTrnId(wsResponse.getStatusCode().is2xxSuccessful() ? trnId : -1 );
            payload.setUuid(uuid);

            hist.setRcptnStatus(wsResponse.getStatusCode().is2xxSuccessful() ? "SEND_OK" : "SEND_FAILED");
            hist.setTrnId(wsResponse.getStatusCode().is2xxSuccessful() ? trnId : -1 );
            operSeqRechgHistRepository.save(hist);
            log.info("이력 저장[oper_seq_rechg_hist] : " + hist);
        }

        return ResponseEntity.ok(reqBody);
    }

    @PostMapping("appPaymentResult/")
    public ResponseEntity<CentralDataTransferAppPaymentResultRequest> appPaymentResult(@RequestBody CentralDataTransferAppPaymentResultRequest reqBody)
    {
        log.info("\n[POST] /datatransfer/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(CentralDataTransferAppPaymentResultRequest.Payload data : reqBody.getPayload())
        {
            log.info("DATA[data] : " + ServerConfig.packPayload(data));

            // WebSocket 서버 호출
            DataTransferRequest ocppReq = new DataTransferRequest();
            ocppReq.setVendorId(data.getVendorId());
            ocppReq.setMessageId("appPaymentResult");
            ocppReq.setData(ServerConfig.packPayload(data.toWebSocketRequeset()).toString());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.CentralSystemDataTransfer)
                    .rechgstId(data.getRechgstId())
                    .rechgrId(data.getRechgrId())
                    .msgId(UUID.randomUUID().toString())
                    .payload(ocppReq)
                    .build();

            webSocketServerRestClient.call(wsReqBody);
            ResponseEntity<?> wsResponse = wsReqBody.getResponse();
            data.setWsResponseCode(wsResponse.getStatusCode().toString());
            data.setWsResponseMessage(wsResponse.getBody());
        }

        return ResponseEntity.ok(reqBody);
    }

    @PostMapping("paymentSet/")
    public ResponseEntity<CentralDataTransferPaymentSetRemoteRequest> paymentSet(@RequestBody CentralDataTransferPaymentSetRemoteRequest reqBody)
    {
        log.info("\n[POST] /datatransfer/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));
        
        
        for(DataTransferPaymentSetModel data : reqBody.getPayload())
        {
            CsmsBoot master = csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(data.getRechgstId(), data.getRechgrId()).orElse(null);
            // WebSocket 서버 호출
            DataTransferRequest ocppReq = new DataTransferRequest();
            ocppReq.setVendorId(master.getKey().getCorpID());
            ocppReq.setMessageId("paymentSet");
            ocppReq.setData(ServerConfig.packPayload(data.toWebSocketRequeset()).toString());
            System.out.println(master.getKey().getCorpID()+ServerConfig.packPayload(data.toWebSocketRequeset()).toString());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.CentralSystemDataTransfer)
                    .rechgstId(data.getRechgstId())
                    .rechgrId(data.getRechgrId())
                    .msgId(UUID.randomUUID().toString())
                    .payload(ocppReq)
                    .build();

            webSocketServerRestClient.call(wsReqBody);
            ResponseEntity<?> wsResponse = wsReqBody.getResponse();
            data.setWsResponseCode(wsResponse.getStatusCode().toString());
            data.setWsResponseMessage(wsResponse.getBody());
        }
        
        return ResponseEntity.ok(reqBody);
    }

    @PostMapping("qrStatus/")
    public ResponseEntity<CentralDataTransferQrStatusRequest> qrStatus(@RequestBody CentralDataTransferQrStatusRequest reqBody) {
        log.info("\n[POST] /datatransfer/qrStatus/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(DataTransferQrStatusModel data : reqBody.getPayload()) {
            CsmsBoot master = csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(data.getRechgstId(), data.getRechgrId()).orElse(null);

            DataTransferRequest ocppReq = new DataTransferRequest();
            ocppReq.setVendorId(master.getKey().getCorpID());
            ocppReq.setMessageId("qrStatus");
            ocppReq.setData(ServerConfig.packPayload(data).toString());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.CentralSystemDataTransfer)
                    .rechgstId(data.getRechgstId())
                    .rechgrId(data.getRechgrId())
                    .msgId(UUID.randomUUID().toString())
                    .payload(ocppReq)
                    .build();

            webSocketServerRestClient.call(wsReqBody);
            ResponseEntity<?> qrResponse = wsReqBody.getResponse();
            log.info("qrStatus 전송 결과: rechgstId={}, rechgrId={}, connectorId={}, httpStatus={}",
                data.getRechgstId(), data.getRechgrId(), data.getConnectorId(), qrResponse.getStatusCode());

            // 급속 충전기는 qrStatus 후 StatusNotification(Preparing)을 보내지 않아 "도킹성공"이 set되지 않음.
            // 완속 충전기는 StatusNotification(Preparing)이 "도킹성공"을 set함(통상 1~3초 내 도착).
            // 즉시 set하면 완속 충전기의 StatusNotification 도착 후 "도킹성공" 중복 저장 → Nuro 앱 변경 감지 실패.
            // 5초 지연 후 "준비완료" 상태 유지 여부 확인:
            //   - 유지됨 → StatusNotification(Preparing) 미도착 = 급속 충전기 → "도킹성공" 설정
            //   - 이미 "도킹성공" → StatusNotification이 먼저 처리 = 완속 충전기 → skip
            if (data.getStatus() == DataTransferStatus.Accepted
                    && qrResponse.getStatusCode().is2xxSuccessful()) {
                final String rechgstId = data.getRechgstId();
                final String rechgrId = data.getRechgrId();
                final String connectorId = data.getConnectorId();
                final String corpId = master.getKey().getCorpID();
                DOCKING_STATUS_SCHEDULER.schedule(() -> {
                    try {
                        TbCarStatus tbCarStatus = tbCarStatusRepository
                                .findByChargeBoxIdAndChargePointIdAndConnectorId(rechgstId, rechgrId, connectorId)
                                .orElse(null);
                        if (tbCarStatus != null && "준비완료".equals(tbCarStatus.getCarStatus())) {
                            tbCarStatus.setCarStatus("도킹성공");
                            tbCarStatusRepository.save(tbCarStatus);
                            log.info("qrStatus 급속 대응(5초 후) - tb_car_status 도킹성공 업데이트: rechgstId={}, rechgrId={}, connectorId={}",
                                rechgstId, rechgrId, connectorId);

                            // MODERNTEC 급속충전기는 qrStatus 후 StatusNotification(Preparing)을 보내지 않아
                            // ChargerStatusController가 oper_rechgr_status를 조회할 때 AVAILABLE을 반환,
                            // RemoteStart 발동이 차단됨. tb_car_status와 함께 oper_rechgr_status도 PREPARING으로 설정.
                            OperRechgrStatus operRechgrStatus = operRechgrStatusRepository
                                    .findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrIdAndKey_CnnctrIdOrderByRegDttmDesc(
                                            corpId, rechgstId, rechgrId, connectorId)
                                    .orElse(null);
                            if (operRechgrStatus != null) {
                                operRechgrStatus.setRechgStatusCd("PREPARING");
                                operRechgrStatus.setPrcsDttm(ServerConfig.now());
                                operRechgrStatusRepository.save(operRechgrStatus);
                                log.info("qrStatus 급속 대응(5초 후) - oper_rechgr_status PREPARING 업데이트: rechgstId={}, rechgrId={}, connectorId={}",
                                    rechgstId, rechgrId, connectorId);
                            } else {
                                log.warn("qrStatus 급속 대응(5초 후) - oper_rechgr_status 레코드 없음: rechgstId={}, rechgrId={}, connectorId={}",
                                    rechgstId, rechgrId, connectorId);
                            }
                        } else {
                            log.debug("qrStatus 급속 대응(5초 후) - 이미 처리됨(상태={}): rechgstId={}, rechgrId={}, connectorId={}",
                                tbCarStatus != null ? tbCarStatus.getCarStatus() : "null", rechgstId, rechgrId, connectorId);
                        }
                    } catch (Exception e) {
                        log.error("qrStatus 급속 대응 지연 업데이트 오류: rechgstId={}, rechgrId={}, connectorId={}", rechgstId, rechgrId, connectorId, e);
                    }
                }, 5, TimeUnit.SECONDS);
            }
        }

        return ResponseEntity.ok(reqBody);
    }
  
}

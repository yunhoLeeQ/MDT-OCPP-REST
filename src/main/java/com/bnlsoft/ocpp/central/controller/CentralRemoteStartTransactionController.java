package com.bnlsoft.ocpp.central.controller;

import com.bnlsoft.ocpp.central.vo.CentralRemoteStartTransactionRequest;
import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtStartHist;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtStartHistRepository;
import com.bnlsoft.ocpp.rest.service.TransactionIdManager;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.req.RemoteStartTransactionRequest;
import com.ocpp.std.v16.type.OcppAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/remotestarttransaction/")
@RequiredArgsConstructor
public class CentralRemoteStartTransactionController
{
    private final CsmsBootRepository csmsBootRepository;
    private final WebSocketServerRestClient webSocketServerRestClient;
    private final OperRmtStartHistRepository operRmtStartHistRepository;
    private final TransactionIdManager transactionIdManager;

    private CsmsBoot getRechgMaster(CentralRemoteStartTransactionRequest.Payload req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId()).orElse(null);
    }

    @PostMapping
    public ResponseEntity<CentralRemoteStartTransactionRequest> post(@RequestBody CentralRemoteStartTransactionRequest reqBody)
    {
        log.info("[POST] /remotestarttransaction/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(CentralRemoteStartTransactionRequest.Payload payload : reqBody.getPayload())
        {
            // 충전기 마스터 조회
            CsmsBoot master = getRechgMaster(payload);
            log.info("충전기마스터[v_csms_boot] : " + ServerConfig.packPayload(master));
            if (master == null)
            {
                payload.setWsResponseCode(HttpStatus.BAD_REQUEST.value()+"");
                payload.setWsResponseMessage("충전기 마스터 정보를 찾을 수 없습니다. : " + payload.getRechgstId() + " + " + payload.getRechgrId());
                continue;
            }

            // 이력 저장 : oper_rmt_start_hist
            OperRmtStartHist.Key key = OperRmtStartHist.Key.builder()
                    .cntrlExcnDttm(ServerConfig.timeOf(reqBody.getCntrlExcnDttm()))
                    .regUserNo(reqBody.getRegUserNo())
                    .corpId(master.getKey().getCorpID())
                    .rechgstId(payload.getRechgstId())
                    .rechgrId(payload.getRechgrId())
                    .cnnctrId("" + payload.getCnnctrId())
                    .build();
            OperRmtStartHist hist = new OperRmtStartHist();
            int trnId = transactionIdManager.getNextTransactionId(payload.getRechgstId(), payload.getRechgrId(), payload.getCnnctrId().toString());
            String uuid = UUID.randomUUID().toString();
            hist.setKey(key);
            hist.setIdTag(payload.getIdTag());
            hist.setUuid(uuid);

            // WebSocket 서버 호출
            RemoteStartTransactionRequest ocppReq = new RemoteStartTransactionRequest();
            ocppReq.setConnectorId(payload.getCnnctrId());
            ocppReq.setIdTag(payload.getIdTag());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.RemoteStartTransaction)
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
            operRmtStartHistRepository.save(hist);
            log.info("이력 저장[oper_rmt_start_hist] : " + hist);
        }

        return ResponseEntity.ok(reqBody);
    }
}

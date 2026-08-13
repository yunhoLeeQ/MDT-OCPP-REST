package com.bnlsoft.ocpp.central.controller;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtEndHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtStartHist;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtEndHistRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtStartHistRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.central.vo.CentralRemoteStopTransactionRequest;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.req.RemoteStopTransactionRequest;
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
@RequestMapping("/remotestoptransaction/")
@RequiredArgsConstructor
public class CentralRemoteStopTransactionController
{
    private final CsmsBootRepository csmsBootRepository;
    private final WebSocketServerRestClient webSocketServerRestClient;
    private final OperRmtStartHistRepository operRmtStartHistRepository;
    private final OperRmtEndHistRepository operRmtEndHistRepository;

    private CsmsBoot getRechgMaster(CentralRemoteStopTransactionRequest.Payload req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId()).orElse(null);
    }

    @PostMapping
    public ResponseEntity<CentralRemoteStopTransactionRequest> post(@RequestBody CentralRemoteStopTransactionRequest reqBody)
    {
        log.info("[POST] /remotestoptransaction/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(CentralRemoteStopTransactionRequest.Payload payload : reqBody.getPayload())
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

            // 이력 저장 : oper_rmt_end_hist
            OperRmtEndHist.Key key = OperRmtEndHist.Key.builder()
                    .cntrlExcnDttm(ServerConfig.timeOf(reqBody.getCntrlExcnDttm()))
                    .regUserNo(reqBody.getRegUserNo())
                    .corpId(master.getKey().getCorpID())
                    .rechgstId(payload.getRechgstId())
                    .rechgrId(payload.getRechgrId())
                    .cnnctrId("" + payload.getCnnctrId())
                    .build();
            OperRmtEndHist hist = new OperRmtEndHist();
            hist.setKey(key);
            hist.setTrnId(payload.getTransactionId());
            hist.setUuid(UUID.randomUUID().toString());

            // WebSocket 서버 호출
            RemoteStopTransactionRequest ocppReq = new RemoteStopTransactionRequest();
            ocppReq.setTransactionId(payload.getTransactionId());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.RemoteStopTransaction)
                    .rechgstId(payload.getRechgstId())
                    .rechgrId(payload.getRechgrId())
                    .msgId(hist.getUuid())
                    .payload(ocppReq)
                    .build();
            webSocketServerRestClient.call(wsReqBody);
            ResponseEntity<?> wsResponse = wsReqBody.getResponse();
            payload.setWsResponseCode(wsResponse.getStatusCode().toString());
            payload.setWsResponseMessage(wsResponse.getBody());

            hist.setRcptnStatus(wsResponse.getStatusCode().is2xxSuccessful() ? "SEND_OK" : "SEND_FAILED");
            operRmtEndHistRepository.save(hist);
            log.info("이력 저장[oper_rmt_end_hist] : " + hist);
        }

        return ResponseEntity.ok(reqBody);
    }
}

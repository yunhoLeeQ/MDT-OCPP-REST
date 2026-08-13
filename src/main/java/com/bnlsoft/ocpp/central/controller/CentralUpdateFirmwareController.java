package com.bnlsoft.ocpp.central.controller;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperFmwUpdHist;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperFmwUpdHistRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.central.vo.CentralUpdateFirmwareRequest;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.req.UpdateFirmwareRequest;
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
@RequestMapping("/updatefirmware/")
@RequiredArgsConstructor
public class CentralUpdateFirmwareController
{
    private final CsmsBootRepository csmsBootRepository;
    private final OperFmwUpdHistRepository operFmwUpdHistRepository;
    private final WebSocketServerRestClient webSocketServerRestClient;

    private CsmsBoot getRechgMaster(CentralUpdateFirmwareRequest.Payload req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId()).orElse(null);
    }

    @PostMapping
    public ResponseEntity<CentralUpdateFirmwareRequest> post(@RequestBody CentralUpdateFirmwareRequest reqBody)
    {
        log.info("\n[POST] /updatefirmware/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(CentralUpdateFirmwareRequest.Payload payload : reqBody.getPayload())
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

            // 이력 저장
            OperFmwUpdHist hist = new OperFmwUpdHist();
            OperFmwUpdHist.Key key = OperFmwUpdHist.Key.builder()
                    .corpID(reqBody.getCorpId())
                    .rechgrID(payload.getRechgrId())
                    .rechgstID(payload.getRechgstId())
                    .cpvendor(reqBody.getCpvendor())
                    .model(reqBody.getModel())
                    .fmwVer(reqBody.getFmwver())
                    .uptReqDttm( ServerConfig.timeOf(reqBody.getUptReqDttm()))
                    .build();
            hist.setKey(key);
            hist.setFileNm(reqBody.getFilename());
            hist.setFilePath(reqBody.getPath());
            hist.setUuid(UUID.randomUUID().toString());
            hist.setRegUserNo(reqBody.getRegUserNo());
            hist.setRegDttm(ServerConfig.now());
            hist.setPrcsUserNo(reqBody.getRegUserNo());
            hist.setPrcsDttm(hist.getRegDttm());
            operFmwUpdHistRepository.save(hist);
            log.info("이력 저장[oper_fmw_upd_hist] : " + ServerConfig.packPayload(hist));

            // WebSocket 서버 호출
            UpdateFirmwareRequest ocppReq = new UpdateFirmwareRequest();
            ocppReq.setLocation(reqBody.getLocation());
            ocppReq.setRetrieveDate(hist.getKey().getUptReqDttm());
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.UpdateFirmware)
                    .rechgstId(payload.getRechgstId())
                    .rechgrId(payload.getRechgrId())
                    .msgId(hist.getUuid())
                    .payload(ocppReq)
                    .build();
            webSocketServerRestClient.call(wsReqBody);
            ResponseEntity<?> wsResponse = wsReqBody.getResponse();
            payload.setWsResponseCode(wsResponse.getStatusCode().toString());
            payload.setWsResponseMessage(wsResponse.getBody());
        }

        return ResponseEntity.ok(reqBody);
    }
}

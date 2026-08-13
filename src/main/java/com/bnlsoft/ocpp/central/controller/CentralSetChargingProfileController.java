
package com.bnlsoft.ocpp.central.controller;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.central.vo.CentralSetChargingProfileRequest;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.req.SetChargingProfileRequest;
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
@RequestMapping("/setchargingprofile/")
@RequiredArgsConstructor
public class CentralSetChargingProfileController
{
    private final CsmsBootRepository csmsBootRepository;
    private final WebSocketServerRestClient webSocketServerRestClient;

    private CsmsBoot getRechgMaster(CentralSetChargingProfileRequest.Payload req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId()).orElse(null);
    }

    @PostMapping
    public ResponseEntity<?> post(@RequestBody CentralSetChargingProfileRequest reqBody)
    {
        log.info("\n[POST] /setchargingprofile/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(CentralSetChargingProfileRequest.Payload payload : reqBody.getPayload())
        {
            CsmsBoot master = getRechgMaster(payload);
            log.info("충전기마스터[v_csms_boot] : " + ServerConfig.packPayload(master));
            if (master == null)
            {
                payload.setWsResponseCode(HttpStatus.BAD_REQUEST.value()+"");
                payload.setWsResponseMessage("충전기 마스터 정보를 찾을 수 없습니다. : " + payload.getRechgstId() + " + " + payload.getRechgrId());
                continue;
            }

            // WebSocket 서버 호출
            SetChargingProfileRequest ocppReq = new SetChargingProfileRequest();
            ocppReq.setCsChargingProfiles(payload.getCsChargingProfiles());
            ocppReq.setConnectorId(payload.getCnnctrId());

            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.builder()
                    .action(OcppAction.SetChargingProfile)
                    .rechgstId(payload.getRechgstId())
                    .rechgrId(payload.getRechgrId())
                    .msgId(UUID.randomUUID().toString())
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

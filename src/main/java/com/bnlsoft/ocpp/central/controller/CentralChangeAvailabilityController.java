package com.bnlsoft.ocpp.central.controller;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtCntrlHist;
import com.bnlsoft.ocpp.rest.ms_database.dto.domain.ExcnDivCode;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRmtCntrlHistRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.central.vo.CentralChangeAvailiabilityRequest;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.req.ChangeAvailablitiyRequest;
import com.ocpp.std.v16.type.AvailabilityType;
import com.ocpp.std.v16.type.OcppAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/changeavailability/")
@RequiredArgsConstructor
public class CentralChangeAvailabilityController
{
    private final CsmsBootRepository csmsBootRepository;
    private final OperRmtCntrlHistRepository operRmtCntrlHistRepository;
    private final WebSocketServerRestClient webSocketServerRestClient;

    private CsmsBoot getRechgMaster(CentralChangeAvailiabilityRequest.Payload req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId()).orElse(null);
    }

    @PostMapping
    public  ResponseEntity<?> post(@RequestBody CentralChangeAvailiabilityRequest reqBody)
    {

        log.info("\n[POST] /changeavailability/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(CentralChangeAvailiabilityRequest.Payload payload : reqBody.getPayload())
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
            OperRmtCntrlHist hist = new OperRmtCntrlHist();
            OperRmtCntrlHist.Key key = OperRmtCntrlHist.Key.builder()
                    .corpID(reqBody.getCorpId())
                    .rechgstID(payload.getRechgstId())
                    .rechgrID(payload.getRechgrId())
                    .cnnctrID(reqBody.getCnnctrId())
                    .uuid(UUID.randomUUID().toString())
                    .trsmDttm(reqBody.getCntrlExcnDttm().withZoneSameLocal(ZoneId.of(ServerConfig.timeZone)))
                    .build();
            hist.setCntrlExcnDttm(key.getTrsmDttm());
            hist.setKey(key);
            hist.setCntrlDivCd(Optional.ofNullable(reqBody.getCntrlDivCd()).map(e -> e.name().toUpperCase()).orElse(null));
            hist.setExcnDivCd(Optional.ofNullable(reqBody.getExcnDivCd()).map(e -> e.name().toUpperCase()).orElse(null));
            hist.setRegDttm(ServerConfig.now());
            hist.setPrcsDttm(hist.getRegDttm());
            hist.setRegUserNo(reqBody.getRegUserNo());
            hist.setPrcsUserNo(reqBody.getRegUserNo());

            operRmtCntrlHistRepository.save(hist);
            log.info("이력 저장[oper_rmt_cntrl_hist] : " + ServerConfig.packPayload(hist));

             // 이력 적재시 대문자 적용 이후 소켓서버로 보낼때의 enum Value 확인
            reqBody.setCntrlDivCd( reqBody.getCntrlDivCd().toCamelCaseElement() );
            // 현재 모든처리 즉시 이루어짐
            reqBody.setExcnDivCd(ExcnDivCode.Instant);

            // WebSocket 서버 호출
            ChangeAvailablitiyRequest ocppReq = new ChangeAvailablitiyRequest();
            ocppReq.setConnectorId(Integer.parseInt(reqBody.getCnnctrId()));
            ocppReq.setType(AvailabilityType.valueOf(reqBody.getCntrlDivCd().toCamelCaseElement().name()));
            WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.<OcppMessage>builder()
                    .action(OcppAction.ChangeAvailability)
                    .rechgstId(payload.getRechgstId())
                    .rechgrId(payload.getRechgrId())
                    .msgId(hist.getKey().getUuid())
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

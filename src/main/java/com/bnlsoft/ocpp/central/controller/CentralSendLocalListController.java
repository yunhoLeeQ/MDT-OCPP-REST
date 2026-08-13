
package com.bnlsoft.ocpp.central.controller;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.central.vo.CentralSendLocalListRequest;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperLocalCertMng;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsCertRepository;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperLocalCertMngRepository;
import com.bnlsoft.ocpp.rest.service.WebSocketServerRestClient;
import com.bnlsoft.ocpp.rest.vo.WebSocketRestRequest;
import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.req.SendLocalListRequest;
import com.ocpp.std.v16.type.AuthorizationData;
import com.ocpp.std.v16.type.AuthorizationStatus;
import com.ocpp.std.v16.type.IdTagInfo;
import com.ocpp.std.v16.type.LocalListUpdateType;
import com.ocpp.std.v16.type.OcppAction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/sendlocallist/")
@RequiredArgsConstructor
public class CentralSendLocalListController
{
    private final CsmsBootRepository csmsBootRepository;
    private final CsmsCertRepository csmsCertRepository;
    private final WebSocketServerRestClient webSocketServerRestClient;
    private final OperLocalCertMngRepository operLocalCertMngRepository;

    private CsmsBoot getRechgMaster(CentralSendLocalListRequest.Payload req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId()).orElse(null);
    }

    private List<CsmsBoot> getCorpMaster(CentralSendLocalListRequest.Payload req)
    {
        return csmsBootRepository.findAllByKey_CorpID(req.getCorpId());
    }

    @PostMapping
    public ResponseEntity<?> post(@RequestBody CentralSendLocalListRequest reqBody)
    {
        log.info("\n[POST] /sendlocallist/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(reqBody));

        for(CentralSendLocalListRequest.Payload payload : reqBody.getPayload())
        {
            

            List<CsmsBoot> bootList = getCorpMaster(payload);
            log.info("충전기마스터[v_csms_boot] : " + ServerConfig.packPayload(bootList));
            
            for(CsmsBoot master : bootList){
                //WebSocket 서버 호출

                if (master == null)
                {
                    payload.setWsResponseCode(HttpStatus.BAD_REQUEST.value()+"");
                    payload.setWsResponseMessage("충전기 마스터 정보를 찾을 수 없습니다. : " + payload.getRechgstId() + " + " + payload.getRechgrId());
                    continue;
                }

                SendLocalListRequest ocppReq = new SendLocalListRequest();
                ocppReq.setListVersion(csmsCertRepository.getCertSeq(master.getKey().getCorpID(), master.getKey().getRechgstID(), master.getKey().getRechgrID()));
                ocppReq.setUpdateType(LocalListUpdateType.Full);
                ocppReq.setLocalAuthorizationList(new ArrayList<>());
                List<String> idTags = csmsCertRepository.findAllByKey_CorpID(master.getKey().getCorpID()).stream()
                        .map(c -> c.getUserTypeCd().name().toUpperCase() + c.getCertCont())
                        .collect(Collectors.toList());
                for (String idTag : idTags)
                {
                    AuthorizationData ad = AuthorizationData.builder()
                            .idTag(idTag)
                            .idTagInfo(new IdTagInfo(null, idTag, AuthorizationStatus.Accepted))
                            .build();
                            ocppReq.getLocalAuthorizationList().add(ad);
                }
                String uuid = UUID.randomUUID().toString();
                WebSocketRestRequest<OcppMessage> wsReqBody = WebSocketRestRequest.builder()
                        .action(OcppAction.SendLocalList)
                        .rechgstId(master.getKey().getRechgstID())
                        .rechgrId(master.getKey().getRechgrID())
                        .msgId(uuid)
                        .payload(ocppReq)
                        .build();
    
                webSocketServerRestClient.call(wsReqBody);

                ResponseEntity<?> wsResponse = wsReqBody.getResponse();
                payload.setWsResponseCode(wsResponse.getStatusCode().toString());
                payload.setWsResponseMessage(wsResponse.getBody());    
                
                OperLocalCertMng operLocalCertMng = new OperLocalCertMng();
                OperLocalCertMng.Key key = OperLocalCertMng.Key.builder()
                .corpId(master.getKey().getCorpID())
                .rechgstId(master.getKey().getRechgstID())
                .rechgrId(master.getKey().getRechgrID())
                .build();
                operLocalCertMng.setKey(key);
                operLocalCertMng.setUptDttm(ServerConfig.now());
                String certStatus = "F";
                if(wsResponse.getStatusCode().is2xxSuccessful())
                    certStatus = "S";
                operLocalCertMng.setCertStatus(certStatus);
                operLocalCertMng.setCertRslt(wsResponse.getBody().toString());
                operLocalCertMng.setUuid(uuid);
                log.info("이력 저장[oper_local_cert_mng]",operLocalCertMng);
                operLocalCertMngRepository.save(operLocalCertMng);

            }
           
        }

        return ResponseEntity.ok(reqBody);
    }
}

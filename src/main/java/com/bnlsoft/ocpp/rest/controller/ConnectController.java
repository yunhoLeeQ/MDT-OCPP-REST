package com.bnlsoft.ocpp.rest.controller;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.repository.CsmsBootRepository;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/rechgstId/{rechgstId}/rechgrId/{rechgrId}/connect/")
@RequiredArgsConstructor
public class ConnectController
{
    private final CsmsBootRepository csmsBootRepository;

    private CsmsBoot getRechgMaster(WSServerRequest req)
    {
        return csmsBootRepository.findByKey_RechgstIDAndKey_RechgrID(req.getRechgstId(), req.getRechgrId()).orElse(null);
    }

    @PostMapping
    public  ResponseEntity<?> postConnect(@ModelAttribute WSServerRequest wsReq)
    {
        log.info("\n[POST] /rechgstId/{rechgstId}/rechgrId/{rechgrId}/connect/ 요청 처리");
        log.info("Request Body : " + ServerConfig.packPayload(wsReq));

        // 충전기 마스터 조회
        CsmsBoot master = getRechgMaster(wsReq);
        log.info("충전기마스터[v_csms_boot] : " + ServerConfig.packPayload(master));
        if(master == null)
            return ResponseEntity.badRequest().body("충전기 마스터 정보를 찾을 수 없습니다. : " + wsReq.getRechgstId() + " + " + wsReq.getRechgrId());
        log.info("응답 : " + ServerConfig.packPayload(master));
        return ResponseEntity.ok(master);
    }
}

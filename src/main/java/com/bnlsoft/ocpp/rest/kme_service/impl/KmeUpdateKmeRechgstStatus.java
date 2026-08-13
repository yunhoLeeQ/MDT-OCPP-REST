package com.bnlsoft.ocpp.rest.kme_service.impl;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgHist;
import com.bnlsoft.ocpp.rest.ms_database.repository.OperRechgHistRepository;
import com.bnlsoft.ocpp.rest.kme_service.KmeAPI;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.req.StatusNotificationRequest;
import com.ocpp.std.v16.type.ChargePointStatus;

import lombok.extern.slf4j.Slf4j;

/*** 환경부 충전기 상태 갱신 
 * @annotaion 충전기 상태와 표시여부를 갱신한다. ***/
@Slf4j
public class KmeUpdateKmeRechgstStatus implements KmeAPI {
    /** 충전소 ID **/
    private String sid; 
    /** 충전기 ID **/
    private String cid;
    /** 충전기 상태 **/
    private String status;
    /** 마지막 충전시작일시 **/
    private String lastTsdt;
    /** 마지막 충전종료일시 **/
    private String lastTedt;
    /** 충전소 ID **/
    private String nowTsdt;

    private OperRechgHistRepository rechgHistRepository;
    private Boolean isCharging = false;
    
    private String getStatusCode(ChargePointStatus status) {
        switch(status) {
            case Faulted:
            case SuspendedEV:
            case SuspendedEVSE:
                return "1"; //return 통신이상
            case Available:
            case Preparing:
                return "2"; //return 충전대기
            case Charging:
            case Finishing:
                return "3"; //return 충전중
            case Unavailable:
            case Pause:
                return "4"; //return 운영중지
            case Maintenance: 
                return "5"; //return 점검중
            case Reserved:
                return "6"; //return 예약중
            default:
                return "0"; //return 알수없음
        }
    }

    @Override
    public String getParameters(String[] args) {
        // Set Values -------------------------------------------------------- //
        // Set Mandatory Values ---------------------------------------------- //
        this.sid = args[0];
        this.cid = args[1];
        this.status = args[2];
        // Set Other Values -------------------------------------------------- //
        this.lastTsdt = args[3];
        this.lastTedt = args[4];

        if (this.lastTedt == "") {
            this.nowTsdt = this.lastTsdt;
            isCharging = true;
        } 

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        
        // Insert Values
        // Insert Mandatory Values
        JsonObject jsonObject = new JsonObject(); //Main Parameter
        JsonArray cstatArray = new JsonArray();  //CSTAT Parameter (Array)
        JsonObject cstat = new JsonObject(); //CSTAT

        cstat.addProperty("sid", this.sid);
        cstat.addProperty("cid", this.cid);
        cstat.addProperty("status", this.status);

        // Insert Other Values
        if (isCharging) {
            cstat.addProperty("nowTsdt", this.nowTsdt);
        }
        else {
            cstat.addProperty("lastTsdt", this.lastTsdt);
            cstat.addProperty("lastTedt", this.lastTedt);
        }

        cstatArray.add(cstat);
        jsonObject.add("cstat", cstatArray); // Add To Main Pramater

        return jsonObject.toString();
    }

    @Override
    public Boolean callAPI(String url, String param) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        HttpEntity<String> httpEntity = new HttpEntity<String>(param, httpHeaders);
        ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.POST, httpEntity, String.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK)
            return true;
        return false;
    }
}
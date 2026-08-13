package com.bnlsoft.ocpp.rest.kme_service.impl;

import java.util.Collections;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.bnlsoft.ocpp.rest.kme_service.KmeAPI;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/*** 충전이력 등록
 * @annotaion 사업자가 회원카드 인증을 통해 발생한 충전이력을 등록한다. ***/
public class KmeInsertKmeRechgHist implements KmeAPI {
    /*** 회원카드 ***/ 
    private String no;
    /*** 충전소ID ***/
    private String sid;
    /*** 충전기 ID ***/
    private String cid;
    /*** 회원카드 소속기관 ID ***/
    private String tbid;
    /*** 충전 시작 일시 ***/
    private String tsdt;
    /*** 충전 종료 일시 ***/
    private String tedt;
    /*** 기관 거래 ID ***/
    private String btid;
    /*** 충전량 ***/
    private String pow;
    /*** 충전금액 ***/
    private String mon;
    /*** 충전기관 단가 ***/
    private String bprice;
    /*** 회원카드 소속기관 단가 ***/
    private String tbprice;
    /*** 충전기관 단가 충전금액 ***/
    private String bmon;


    @Override
    public String getParameters(String[] args) {
        // 필수값 삽입
        this.no = args[0];
        this.sid = args[1];
        this.cid = args[2];
        this.tbid = args[3];
        this.tsdt = args[4];
        this.tedt = args[5];
        this.pow = args[6];
        this.mon = args[7];
        this.btid = sid+cid;

        //JSON 객체 생성
        JsonObject jsonObject = new JsonObject(); //Main Parameter
        JsonArray tradeArray = new JsonArray(); //Trade Array Parameter
        JsonObject trade = new JsonObject();  //Trade Parameter

        //Trade 삽입
        trade.addProperty("no", this.no);
        trade.addProperty("sid", this.sid);
        trade.addProperty("cid", this.cid);
        trade.addProperty("tbid", this.tbid);
        trade.addProperty("tsdt", this.tsdt);
        trade.addProperty("tedt", this.tedt);
        trade.addProperty("pow", this.pow);
        trade.addProperty("mon", this.mon);
        trade.addProperty("btid", this.btid);
        //필수가 아닌 값들은 보류
        //trade.addProperty("bprice", this.bprice); // Not Mandarory
        //trade.addProperty("tbprice", this.tbprice); // Not Mandarory
        //trade.addProperty("bmon", this.bmon); // Not Mandarory

        tradeArray.add(trade); //TradeArray에 삽입
        jsonObject.add("trade", tradeArray); // Add To Main Pramater

        return jsonObject.toString();
    }

    @Override
    public Boolean callAPI(String url,String param) {
        RestTemplate restTemplate = new RestTemplate();

        //HTTP 헤더 세팅
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        //API호출
        HttpEntity<String> httpEntity = new HttpEntity<String>(param, httpHeaders);
        ResponseEntity<String> responseEntity = restTemplate.exchange(url, HttpMethod.POST, httpEntity, String.class);

        //API호출 결과 확인
        if (responseEntity.getStatusCode() == HttpStatus.OK) {
            JsonElement jsonElement = JsonParser.parseString(responseEntity.getBody());
            String result = jsonElement.getAsJsonObject().get("result").getAsString();
            if (result.equals("0")) return true; //성공
        }
        return false; //실패
    }
}

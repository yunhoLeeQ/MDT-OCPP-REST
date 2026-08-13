package com.bnlsoft.ocpp.rest.kme_service.impl;

import java.util.Collections;

import com.bnlsoft.ocpp.rest.service.req.AuthorizeRequestHandler;
import jdk.swing.interop.SwingInterOpUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.kme_service.KmeAPI;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.req.AuthorizeRequest;

/*** 환경부 회원카드 조회 
 * @annotaion 회원카드를 조회 한다. ***/
public class KmeSelectKmeCard implements KmeAPI {
    /**  카드번호 **/
    private String cardno;
    private String romingData = "";
    private int romingResult = 0;
    private String certOperatorBy = "";

    public String getRomingData() {
        return romingData;
    }

    public int getRomingResult() {
        return romingResult;
    }

    public String getCertOperatorBy() {
        return certOperatorBy;
    }
    
    @Override
    public String getParameters(String[] args) {
        cardno = args[0];

        // Insert Values
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("cardno", cardno);

        return jsonObject.toString();
    }

    /*** 환경부 회원카드 조회 ***/
    @Override
    public Boolean callAPI(String url, String param) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders httpHeaders = new HttpHeaders(); //HTTP 헤더 세팅
        httpHeaders.setContentType(MediaType.APPLICATION_JSON);
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

        String requestUrl = url + param;
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(requestUrl, null, String.class); //API 호출
        //API 호출 결과 확인
        if (responseEntity.getStatusCode() == HttpStatus.OK) {
            JsonElement jsonElement = JsonParser.parseString(responseEntity.getBody());
            this.romingData = String.valueOf(jsonElement).replace("\\", ""); // roamingdata 보기 유리하게 수정
            this.romingResult = jsonElement.getAsJsonObject().get("code").getAsInt();

            JsonObject dataObject = JsonParser.parseString(jsonElement.getAsJsonObject().get("data").getAsString()).getAsJsonObject();
            String result = dataObject.getAsJsonObject().get("result").getAsString(); // api 호출의 성공 유무

            if (result.equals("0")) {
                JsonArray cardArray = dataObject.getAsJsonArray("card"); // card 배열 가져오기
                int cardCnt = jsonElement.getAsJsonObject().get("meCount").getAsInt(); // card 배열의 첫 번째 요소 가져오기

                if (cardCnt == 1) { // 카드가 존재할 때 즉, 환경부 인증에 성공했을때
                    JsonObject cardObject = cardArray.get(0).getAsJsonObject();
                    this.certOperatorBy = cardObject.get("bid").getAsString(); // 인증 기관코드 추출
                    String res_stop = cardObject.get("stop").getAsString(); // 카드의 정지 여부
                    if (res_stop.equals("N")) return true; // 카드가 활정지 되지 않았을때 인증 성공 true return
                    return false;
                }
            }
        }
        return false; // 실패
    }

}

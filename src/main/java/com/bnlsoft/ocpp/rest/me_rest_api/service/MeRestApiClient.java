package com.bnlsoft.ocpp.rest.me_rest_api.service;

import com.bnlsoft.ocpp.rest.me_rest_api.dto.MeChargerHistoryDto;
import com.bnlsoft.ocpp.rest.me_rest_api.dto.MeChargerStatusDto;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;


@Service
public class MeRestApiClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String BASE_URL = "http://222.239.231.72:30000/me/send";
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

    public ResponseEntity<String> sendStatus(MeChargerStatusDto dto) {
        String url = BASE_URL + "/status";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<MeChargerStatusDto> request = new HttpEntity<>(dto, headers);
        return restTemplate.postForEntity(url, request, String.class);
    }

    public ResponseEntity<String> sendTrade(MeChargerHistoryDto dto) {
        String url = BASE_URL + "/trade";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<MeChargerHistoryDto> request = new HttpEntity<>(dto, headers);
        return restTemplate.postForEntity(url, request, String.class);
    }

    public boolean sendAuth(String userCardNo){
        String url = BASE_URL + "/auth";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        JsonObject obj = new JsonObject();
        obj.addProperty("cardno", userCardNo);
        HttpEntity<String> request = new HttpEntity<>(obj.toString(), headers);

        ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, request, String.class); //API 호출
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

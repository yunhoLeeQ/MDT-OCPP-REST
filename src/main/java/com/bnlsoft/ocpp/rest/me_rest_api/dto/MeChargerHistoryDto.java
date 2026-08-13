package com.bnlsoft.ocpp.rest.me_rest_api.dto;

import lombok.Data;

//환경부 충전이력 전송용 DTO
@Data
public class MeChargerHistoryDto {
    private String no;       // 회원카드 번호
    private String sid;      // 충전소ID
    private String cid;      // 충전기ID
    private String tbid;     // 회원카드 소속기관ID
    private String tsdt;     // 충전 시작 일시
    private String tedt;     // 충전 종료 일시
    private String btid;     // 내부 거래ID
    private String pow;      // 충전량 (Wh)
    private String mon;      // 충전금액 (원)
    private String bprice;
    private String tbprice;
    private String bmon;
}

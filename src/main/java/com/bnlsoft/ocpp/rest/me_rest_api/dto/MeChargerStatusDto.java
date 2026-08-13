package com.bnlsoft.ocpp.rest.me_rest_api.dto;

import lombok.Data;

//환경부 충전기 상태 갱신을 위한 DTO
@Data
public class MeChargerStatusDto {
    private String sid;     // 충전소ID
    private String cid;     // 충전기ID
    private String status;  // 상태코드
    private String last_tsdt;
    private String last_tedt;
    private String now_tsdt;

}

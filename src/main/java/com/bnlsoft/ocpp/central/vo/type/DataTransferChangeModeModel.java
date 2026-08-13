package com.bnlsoft.ocpp.central.vo.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferChangeModeModel implements DataTransferPayloadData
{
    private String corpId;
    private String rechgstId;
    private String rechgrId;
    private String cnnctrId;
    private Integer rechgAmt;
    private Integer rechgElec;
    private String HH00;
    private String HH01;
    private String HH02;
    private String HH03;
    private String HH04;
    private String HH05;
    private String HH06;
    private String HH07;
    private String HH08;
    private String HH09;
    private String HH10;
    private String HH11;
    private String HH12;
    private String HH13;
    private String HH14;
    private String HH15;
    private String HH16;
    private String HH17;
    private String HH18;
    private String HH19;
    private String HH20;
    private String HH21;
    private String HH22;
    private String HH23;
    private String uuid;
    private String wsResponseCode;
    private Object wsResponseMessage;

    public WebSocketRequest toWebSocketRequeset()
    {
        return WebSocketRequest.builder()
                .connectorId( Integer.parseInt(StringUtils.hasText(this.getCnnctrId()) ? this.getCnnctrId() : "0" ))
                .rechgAmt(this.getRechgAmt())
                .rechgElec(this.getRechgElec())
                .HH00(this.getHH00())
                .HH01(this.getHH01())
                .HH02(this.getHH02())
                .HH03(this.getHH03())
                .HH04(this.getHH04())
                .HH05(this.getHH05())
                .HH06(this.getHH06())
                .HH07(this.getHH07())
                .HH08(this.getHH08())
                .HH09(this.getHH09())
                .HH10(this.getHH10())
                .HH11(this.getHH11())
                .HH12(this.getHH12())
                .HH13(this.getHH13())
                .HH14(this.getHH14())
                .HH15(this.getHH15())
                .HH16(this.getHH16())
                .HH17(this.getHH17())
                .HH18(this.getHH18())
                .HH19(this.getHH19())
                .HH20(this.getHH20())
                .HH21(this.getHH21())
                .HH22(this.getHH22())
                .HH23(this.getHH23())
                .build();
    }

    @Builder
    @Data
    public static class WebSocketRequest
    {
        private Integer connectorId;
        private Integer rechgAmt;
        private Integer rechgElec;
        private String HH00;
        private String HH01;
        private String HH02;
        private String HH03;
        private String HH04;
        private String HH05;
        private String HH06;
        private String HH07;
        private String HH08;
        private String HH09;
        private String HH10;
        private String HH11;
        private String HH12;
        private String HH13;
        private String HH14;
        private String HH15;
        private String HH16;
        private String HH17;
        private String HH18;
        private String HH19;
        private String HH20;
        private String HH21;
        private String HH22;
        private String HH23;
    }
}

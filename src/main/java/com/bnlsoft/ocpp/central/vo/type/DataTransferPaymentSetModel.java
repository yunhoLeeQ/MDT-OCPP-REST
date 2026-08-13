package com.bnlsoft.ocpp.central.vo.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferPaymentSetModel implements DataTransferPayloadData
{
    private String rechgstId;
    private String rechgrId;
    private Integer cnnctrId;
    private Integer paymentType;
    private Float paymentAmount;
    private String wsResponseCode;
    private Object wsResponseMessage;

    public WebSocketRequest toWebSocketRequeset()
    {
        return WebSocketRequest.builder()
                .connectorId(this.getCnnctrId())
                .paymentType(this.getPaymentType())
                .paymentAmount(this.getPaymentAmount())
                .build();
    }
    @Builder
    @Data
    public static class WebSocketRequest
    {
        private Integer connectorId;
        private Integer paymentType;
        private Float paymentAmount;
    }
}
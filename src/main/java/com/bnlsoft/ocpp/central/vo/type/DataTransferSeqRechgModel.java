package com.bnlsoft.ocpp.central.vo.type;

import org.springframework.util.StringUtils;

import com.ocpp.std.v16.type.ChargingProfile;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferSeqRechgModel implements DataTransferPayloadData
{
    private String rechgstId;
    private String rechgrId;
    private Integer cnnctrId;
    private String idTag;
    private Integer trnId;
    private String uuid;
    private ChargingProfile chargingProfile;
    private String wsResponseCode;
    private Object wsResponseMessage;

    public WebSocketRequest toWebSocketRequeset()
    {
        return WebSocketRequest.builder()
                .connectorId(this.getCnnctrId())
                .idTag(this.getIdTag())
                .build();
    }
    @Builder
    @Data
    public static class WebSocketRequest
    {
        private Integer connectorId;
        private String idTag;
    }
}

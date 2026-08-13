package com.bnlsoft.ocpp.central.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralUnlockConnectorRequest
{
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private Integer cnnctrId;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

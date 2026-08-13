package com.bnlsoft.ocpp.central.vo;

import com.ocpp.std.v16.type.MessageTrigger;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralTriggerMessageRequest
{
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private MessageTrigger requestedMessage;
        private Integer cnnctrId;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.MessageTrigger;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class TriggerMessageRequest implements OcppReqMessage
{
    private MessageTrigger requestedMessage;
    private Integer connectorId;
}

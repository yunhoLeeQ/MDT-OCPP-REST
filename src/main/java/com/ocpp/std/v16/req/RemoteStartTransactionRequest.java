package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class RemoteStartTransactionRequest implements OcppReqMessage
{
    private Integer connectorId;
    private String idTag;
}

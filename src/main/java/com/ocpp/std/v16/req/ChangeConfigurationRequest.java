package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class ChangeConfigurationRequest implements OcppReqMessage
{
    private String key;
    private String value;
}

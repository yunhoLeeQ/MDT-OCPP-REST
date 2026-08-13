package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class GetConfigurationRequest implements OcppReqMessage
{
    private List<String> key;
}

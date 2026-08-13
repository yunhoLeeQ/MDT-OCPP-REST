package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Data
@EqualsAndHashCode(callSuper=false)
public class MeterValuesRequest implements OcppReqMessage
{
    private Integer connectorId;
    private Integer transactionId;
    private String meterValue;
}
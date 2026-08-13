package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
public class GetDiagnosticsRequest implements OcppReqMessage
{
    private String location;
    private Integer retries;
    private Integer retryInterval;
    private ZonedDateTime startTime;
    private ZonedDateTime stopTime;
}

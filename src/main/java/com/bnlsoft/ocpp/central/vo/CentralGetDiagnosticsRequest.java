package com.bnlsoft.ocpp.central.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralGetDiagnosticsRequest
{
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private String location;
        private Integer retries;
        private Integer retryInterval;
        private ZonedDateTime startTime;
        private ZonedDateTime stopTime;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

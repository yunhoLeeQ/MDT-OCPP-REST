package com.bnlsoft.ocpp.central.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralCancelReservationRequest
{
    private List<CentralChangeAvailiabilityRequest.Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

package com.bnlsoft.ocpp.central.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralReserveNowRequest
{
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private Integer cnnctrId;
        private ZonedDateTime expiryDate;
        private String idTag;
        private String parentIdTag;
        private Integer reservationId;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

package com.bnlsoft.ocpp.central.vo;

import com.ocpp.std.v16.type.ChargingProfile;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralRemoteStartTransactionRequest
{
    private String regUserNo;
    private ZonedDateTime cntrlExcnDttm;
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private Integer cnnctrId;
        private String idTag;
        private Integer trnId;
        private String uuid;
        private ChargingProfile chargingProfile;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

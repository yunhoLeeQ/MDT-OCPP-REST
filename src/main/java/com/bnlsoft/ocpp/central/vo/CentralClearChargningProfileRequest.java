package com.bnlsoft.ocpp.central.vo;

import com.ocpp.std.v16.type.ChargingProfilePurposeType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralClearChargningProfileRequest
{
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private Integer id;
        private Integer cnnctrId;
        private ChargingProfilePurposeType chargingProfilePurpose;
        private Integer stackLevel;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

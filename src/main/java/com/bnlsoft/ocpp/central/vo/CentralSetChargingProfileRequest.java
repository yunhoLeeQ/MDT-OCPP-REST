package com.bnlsoft.ocpp.central.vo;

import com.ocpp.std.v16.type.ChargingProfile;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralSetChargingProfileRequest
{
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private Integer cnnctrId;
        private ChargingProfile csChargingProfiles;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

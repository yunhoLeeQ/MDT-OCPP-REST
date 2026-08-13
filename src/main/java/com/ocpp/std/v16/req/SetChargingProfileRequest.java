package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.ChargingProfile;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class SetChargingProfileRequest implements OcppReqMessage
{
    private Integer connectorId;
    private ChargingProfile csChargingProfiles;
}

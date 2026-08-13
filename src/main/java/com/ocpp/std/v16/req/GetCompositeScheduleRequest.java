package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.ChargingRateUnitType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class GetCompositeScheduleRequest implements OcppReqMessage
{
    private Integer connectorId;
    private Integer duration;
    private ChargingRateUnitType chargingRateUnit;
}

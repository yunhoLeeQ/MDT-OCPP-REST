package com.ocpp.std.v16.type;

import java.time.ZonedDateTime;

public class ChargingSchedule
{
    private Integer duration;
    private ZonedDateTime startSchedule;
    private ChargingRateUnitType chargingRateUnit;
    private ChargingSchedulePeriod chargingSchedulePeriod;
    private Float minChargingRate;
}

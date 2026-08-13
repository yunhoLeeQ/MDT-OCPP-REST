package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.ChargingSchedule;
import com.ocpp.std.v16.type.GetCompositeScheduleStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
public class GetCompositeScheduleConfirmation implements OcppConfMessage
{
    private GetCompositeScheduleStatus status;
    private Integer connectirId;
    private ZonedDateTime scheduleStart;
    private ChargingSchedule chargingSchedule;
}

package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.ChargingProfileStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class SetChargingProfileConfirmation implements OcppConfMessage
{
    private ChargingProfileStatus status;
}

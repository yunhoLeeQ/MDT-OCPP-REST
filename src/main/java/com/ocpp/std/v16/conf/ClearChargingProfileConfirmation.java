package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.ClearChargingProfileStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ClearChargingProfileConfirmation implements OcppConfMessage
{
    private ClearChargingProfileStatus status;
}

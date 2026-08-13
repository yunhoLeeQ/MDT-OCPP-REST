package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.RegistrationStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
public class BootNotificationConfirmation implements OcppConfMessage
{
    private ZonedDateTime currentTime;
    private Integer interval;
    private RegistrationStatus status;
}

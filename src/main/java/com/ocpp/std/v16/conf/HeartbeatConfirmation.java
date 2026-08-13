package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
public class HeartbeatConfirmation implements OcppConfMessage
{
	private ZonedDateTime currentTime;
}

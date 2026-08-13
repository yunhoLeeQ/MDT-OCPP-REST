package com.ocpp.std.v16.type;

import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class MeterValue
{
	private ZonedDateTime timestamp;
	private SampledValue[] sampledValue;
}

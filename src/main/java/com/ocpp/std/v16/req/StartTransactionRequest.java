package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
public class StartTransactionRequest implements OcppReqMessage
{
	private String connectorId;
	private String idTag;
	private String meterStart;
	private String reservationId;
	private ZonedDateTime timestamp;
}

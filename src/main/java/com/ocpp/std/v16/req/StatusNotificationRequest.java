package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.ChargePointErrorCode;
import com.ocpp.std.v16.type.ChargePointStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
public class StatusNotificationRequest implements OcppReqMessage
{
	private Integer connectorId;
	private ChargePointErrorCode errorCode;
	private String info;
	private ChargePointStatus status;
	private ZonedDateTime timestamp;
	private String vendorId;
	private String vendorErrorCode;
	private String chargeBoxSerialNumber;
	private String chargePointSerialNumber;
}

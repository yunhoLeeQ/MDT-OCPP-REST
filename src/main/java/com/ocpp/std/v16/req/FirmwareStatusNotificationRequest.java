package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.FirmwareStatus;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(callSuper=false)
public class FirmwareStatusNotificationRequest implements OcppReqMessage
{
	private FirmwareStatus status;
}

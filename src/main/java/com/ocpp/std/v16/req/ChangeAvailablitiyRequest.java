package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.AvailabilityType;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class ChangeAvailablitiyRequest implements OcppReqMessage
{
	private Integer connectorId;
	private AvailabilityType type;
}

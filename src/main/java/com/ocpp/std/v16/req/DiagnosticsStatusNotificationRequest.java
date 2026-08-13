package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.DiagnosticsStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class DiagnosticsStatusNotificationRequest implements OcppReqMessage
{
    DiagnosticsStatus status;
}

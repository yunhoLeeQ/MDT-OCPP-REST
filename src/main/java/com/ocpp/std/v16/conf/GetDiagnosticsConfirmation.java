package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class GetDiagnosticsConfirmation implements OcppConfMessage
{
    private String fileName;
}

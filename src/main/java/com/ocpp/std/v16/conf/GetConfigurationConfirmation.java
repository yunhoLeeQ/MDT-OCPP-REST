package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.KeyValue;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class GetConfigurationConfirmation implements OcppConfMessage
{
    private KeyValue configurationKey;
    private List<String> unknownKey;
}

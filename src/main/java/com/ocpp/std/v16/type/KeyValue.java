package com.ocpp.std.v16.type;

import lombok.Data;

@Data
public class KeyValue
{
    private String key;
    private boolean readonly;
    private String value;
}

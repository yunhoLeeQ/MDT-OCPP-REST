package com.ocpp.std.v16.type;

import lombok.Data;

@Data
public class SampledValue
{
    private String value;
    private String context;
    private ValueFormat format;
    private String measurand;
    private String phase;
    private Location location;
    private String unit;
}
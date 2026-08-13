package com.ocpp.std.v16.type;

import java.time.ZonedDateTime;

public class ChargingProfile
{
    private Integer chargingProfileId;
    private Integer transactionId;
    private Integer stackLevel;
    private ChargingProfilePurposeType chargingProfilePurpose;
    private ChargingProfileKindType chargingProfileKind;
    private RecurrencyKindType recurrencyType;
    private ZonedDateTime validFrom;
    private ZonedDateTime validTo;
}

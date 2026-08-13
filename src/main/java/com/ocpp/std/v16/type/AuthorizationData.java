package com.ocpp.std.v16.type;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthorizationData
{
    private String idTag;
    private IdTagInfo idTagInfo;
}

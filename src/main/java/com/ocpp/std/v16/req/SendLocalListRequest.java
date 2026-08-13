package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.AuthorizationData;
import com.ocpp.std.v16.type.LocalListUpdateType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class SendLocalListRequest implements OcppReqMessage
{
    private int listVersion;
    private List<AuthorizationData> localAuthorizationList;
    private LocalListUpdateType updateType;
}

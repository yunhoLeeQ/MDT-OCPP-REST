package com.bnlsoft.ocpp.central.vo;

import com.ocpp.std.v16.type.AuthorizationData;
import com.ocpp.std.v16.type.LocalListUpdateType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralSendLocalListRequest
{
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private String corpId;
        private int listVersion;
        private List<AuthorizationData> localAuthorizationList;
        private LocalListUpdateType updateType;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

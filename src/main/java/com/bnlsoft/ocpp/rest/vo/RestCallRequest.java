package com.bnlsoft.ocpp.rest.vo;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;

@Data
public class RestCallRequest<T extends OcppReqMessage>
{
    private String msgId;
    private String payload;

    public T getPayloadInstance(Class<T> type)
    {
        return ServerConfig.unpackPayload(payload, type);
    }
}

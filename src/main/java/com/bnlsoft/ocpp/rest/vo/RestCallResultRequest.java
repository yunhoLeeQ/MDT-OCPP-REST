package com.bnlsoft.ocpp.rest.vo;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.ocpp.std.v16.OcppConfMessage;
import lombok.Data;

@Data
public class RestCallResultRequest<T extends OcppConfMessage>
{
    private String msgId;
    private String payload;

    public T getPayloadInstance(Class<T> type)
    {
        return ServerConfig.unpackPayload(payload, type);
    }
}

package com.bnlsoft.ocpp.rest.vo;

import com.ocpp.std.v16.OcppMessage;
import com.ocpp.std.v16.type.OcppAction;
import lombok.Builder;
import lombok.Data;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@Data
@Builder
public class WebSocketRestRequest<T extends OcppMessage>
{
    private String rechgstId;
    private String rechgrId;
    private String msgId;
    private OcppAction action;
    private T payload;

    private String endpoint;
    private Map<String, Object> requestBody;
    private ResponseEntity<?> response;

    public void fill(WSServerRequest wsReq)
    {
        this.rechgstId = wsReq.getRechgstId();
        this.rechgrId = wsReq.getRechgrId();
    }
}

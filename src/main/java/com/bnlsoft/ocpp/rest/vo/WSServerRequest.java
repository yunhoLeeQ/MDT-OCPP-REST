package com.bnlsoft.ocpp.rest.vo;

import lombok.Data;

@Data
public class WSServerRequest
{
    private String rechgstId;
    private String rechgrId;
    private String actionSimpleName;

    public void fill(WSServerRequest wsReq)
    {
        this.rechgstId = wsReq.getRechgstId();
        this.rechgrId = wsReq.getRechgrId();
    }
}

package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class DataTransferRequest implements OcppReqMessage
{
    private String vendorId;
    private String messageId;
    private String data;
    private String status;
}
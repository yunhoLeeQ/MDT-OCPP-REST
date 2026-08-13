package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
public class ReserveNowRequest implements OcppReqMessage
{
    private Integer connectorId;
    private ZonedDateTime expiryDate;
    private String idTag;
    private String parentIdTag;
    private Integer reservationId;
}

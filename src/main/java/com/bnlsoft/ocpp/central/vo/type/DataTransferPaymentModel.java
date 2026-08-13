package com.bnlsoft.ocpp.central.vo.type;

import java.time.ZonedDateTime;

import com.ocpp.std.v16.type.UserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferPaymentModel implements DataTransferPayloadData
{
    private String chargeBoxSerialNumber;
    private String chargePointSerialNumber;
    private Integer connectorId;
    private Integer transactionId;
    private String idTag;
    private ZonedDateTime timestamp;
    private PaymentInfo paymentInfo;

    public UserType getUserType()
    {
        return UserType.idTagOf(idTag);
    }

    public String getCertCont()
    {
        return idTag.substring(1);
    }

}

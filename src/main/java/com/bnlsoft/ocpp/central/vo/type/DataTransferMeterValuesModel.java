package com.bnlsoft.ocpp.central.vo.type;

import com.ocpp.std.v16.type.UserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferMeterValuesModel implements DataTransferPayloadData
{
    String chargeBoxSerialNumber;
    String chargePointSerialNumber;
    String connectorId;
    Integer transactionId;
    String idTag;
    ZonedDateTime timestamp;
    Float power;
    Integer eps;
    Float ecu;
    BigDecimal accWh;
    Double accTickWh;
    Integer accTickTime;
    Integer rechgHr;
    Integer remnHr;
    Integer btrRm;
    BigDecimal slprcUpc;
    Double crtrUpc;

    public UserType getUserType()
    {
        return UserType.idTagOf(idTag);
    }

    public String getCertCont()
    {
        return idTag.substring(1);
    }

}

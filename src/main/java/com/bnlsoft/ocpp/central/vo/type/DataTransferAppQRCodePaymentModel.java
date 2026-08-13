package com.bnlsoft.ocpp.central.vo.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferAppQRCodePaymentModel implements DataTransferPayloadData
{
    private String chargeBoxSerialNumber;
    private String chargePointSerialNumber;
    private Integer connectorId;
    private String idTag;
    private String timestamp;
    private AppPayType paytype;
    private Float amount;
    private String paymentTransaction;
}

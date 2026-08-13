package com.bnlsoft.ocpp.central.vo.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferChargingAlarmModel implements DataTransferPayloadData
{
   
    private Integer connectorId;
    private Integer msgType;
    private Integer transactionId;
    private String idTag;
    private String phoneNum;

}

package com.bnlsoft.ocpp.central.vo.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferStatusNotiModel implements DataTransferPayloadData
{
    private String connectorId;
    private String status;
}

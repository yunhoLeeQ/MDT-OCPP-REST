package com.bnlsoft.ocpp.central.vo.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferAuthorizeModel implements DataTransferPayloadData {
    private Integer connectorId;
    private String idTag;
}

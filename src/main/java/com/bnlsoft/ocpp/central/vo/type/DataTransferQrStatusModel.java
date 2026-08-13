package com.bnlsoft.ocpp.central.vo.type;

import com.bnlsoft.ocpp.rest.ms_database.dto.domain.DataTransferStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferQrStatusModel implements DataTransferPayloadData {
    private String corpId;
    private String rechgstId;
    private String rechgrId;
    private String connectorId;
    private DataTransferStatus status;
}
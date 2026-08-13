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
public class DataTransferUnitPriceModel implements DataTransferPayloadData
{
    private String msgId;
    private DataTransferStatus status;
    private Data data;

    @Builder
    @lombok.Data
    public static class Data
    {
        private String UnitPrice;
        private Float CrtrUnitPrice;
    }
}

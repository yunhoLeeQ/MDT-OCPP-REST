package com.bnlsoft.ocpp.central.vo;

import com.bnlsoft.ocpp.central.vo.type.DataTransferQrStatusModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralDataTransferQrStatusRequest {
    private ZonedDateTime timestamp;
    private List<DataTransferQrStatusModel> payload;
}
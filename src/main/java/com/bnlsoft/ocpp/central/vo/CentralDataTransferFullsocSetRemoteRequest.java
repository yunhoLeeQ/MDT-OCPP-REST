package com.bnlsoft.ocpp.central.vo;

import com.bnlsoft.ocpp.central.vo.type.DataTransferChangeModeModel;
import com.bnlsoft.ocpp.central.vo.type.DataTransferFullsocSetModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralDataTransferFullsocSetRemoteRequest
{
    private ZonedDateTime timestamp;
    private List<DataTransferFullsocSetModel> payload;
}

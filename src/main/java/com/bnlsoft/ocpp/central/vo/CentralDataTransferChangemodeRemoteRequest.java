package com.bnlsoft.ocpp.central.vo;

import com.bnlsoft.ocpp.central.vo.type.DataTransferChangeModeModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralDataTransferChangemodeRemoteRequest
{
    private String regUserNo;
    private ZonedDateTime cntrlExcnDttm;
    private List<DataTransferChangeModeModel> payload;
}

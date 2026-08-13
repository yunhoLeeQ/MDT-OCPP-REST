package com.bnlsoft.ocpp.central.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.List;

import com.bnlsoft.ocpp.central.vo.type.DataTransferSeqRechgModel;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralDataTransferSeqRechgRemoteRequest
{
    private String regUserNo;
    private ZonedDateTime cntrlExcnDttm;
    private List<DataTransferSeqRechgModel> payload;
}

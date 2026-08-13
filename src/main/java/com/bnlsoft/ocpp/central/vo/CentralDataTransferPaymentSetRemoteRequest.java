package com.bnlsoft.ocpp.central.vo;

import java.time.ZonedDateTime;
import java.util.List;

import com.bnlsoft.ocpp.central.vo.type.DataTransferPaymentSetModel;

import lombok.Data;
import lombok.EqualsAndHashCode;


@Data
@EqualsAndHashCode(callSuper=false)
public class CentralDataTransferPaymentSetRemoteRequest
{
    
    private String regUserNo;
    private ZonedDateTime cntrlExcnDttm;
    private List<DataTransferPaymentSetModel> payload;
}
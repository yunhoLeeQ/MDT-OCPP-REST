package com.bnlsoft.ocpp.central.vo.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class PaymentInfo
{
    private String tid;
    private String trantype;
    private String errcode;
    private String cardno;
    private Integer halbu;
    private Integer tamt;
    private String trandate;
    private String trantime;
    private String authno;
    private String merno;
    private String tran_serial;
    private String stlinst;
    private String reqinst;
    private String signpath;
    private String msg1;
    private String msg2;
    private String msg3;
    private String msg4;

    public PaymentTrantType getTranTypeElem()
    {
        return PaymentTrantType.codeOf(trantype);
    }

    public PaymentErrorCode getErrorCodeElem()
    {
        return PaymentErrorCode.codeOf(errcode);
    }
}

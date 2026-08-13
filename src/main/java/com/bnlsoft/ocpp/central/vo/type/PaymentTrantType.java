package com.bnlsoft.ocpp.central.vo.type;

import java.util.Arrays;

public enum PaymentTrantType
{
    PaymentSuccess("0210", "승인"),
    PaymentCancel("0430", "취소"),
    PartialCancel("0431", "부분취소");

    private String code, label;

    PaymentTrantType(String code, String label)
    {
        this.code = code;
        this.label = label;
    }

    public String getCode()
    {
        return code;
    }

    public String getLabel()
    {
        return label;
    }

    public static PaymentTrantType codeOf(String code)
    {
        return Arrays.stream(values())
                .filter( e -> e.getCode().equals(code))
                .findFirst()
                .orElseThrow();
    }
}

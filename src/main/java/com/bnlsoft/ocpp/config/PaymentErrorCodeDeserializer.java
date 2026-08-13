package com.bnlsoft.ocpp.config;

import com.bnlsoft.ocpp.central.vo.type.PaymentErrorCode;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

public class PaymentErrorCodeDeserializer extends JsonDeserializer<PaymentErrorCode>
{
    @Override
    public PaymentErrorCode deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JacksonException
    {
        return PaymentErrorCode.codeOf(p.getText());
    }
}

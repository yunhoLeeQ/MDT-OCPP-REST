package com.bnlsoft.ocpp.central.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralDataTransferAppPaymentResultRequest
{
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private String vendorId;
        private String paymentTransaction;
        private AppPaymentResutlStatus status;
        private String resultString;
        private String wsResponseCode;
        private Object wsResponseMessage;

        public Map<String, Object> toWebSocketRequeset()
        {
            Map<String, Object> map = new HashMap<>();
            map.put("paymentTransaction", paymentTransaction);
            map.put("status", status.name());
            map.put("resultString", resultString);
            return map;
        }
    }

    public static enum AppPaymentResutlStatus
    {
        Success,
        Fail
    }
}

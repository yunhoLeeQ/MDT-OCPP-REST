package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper=false)
public class ConnectConfirmation implements OcppConfMessage
{
    private Key key;
    private String model;
    private String cpvendor;
    private Integer interval;
    private ZonedDateTime currenttime;
    private String fmwVer;
    private String meterSn;
    private String meterType;
    private Integer meterInterval;
    private Integer cntnWaitHr;
    private String localCertUseYn;
    private String iccid;
    private String imsi;

    @Builder
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        private String corpId;
        private String rechgstId;
        private String rechgrId;
    }
}

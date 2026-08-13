package com.bnlsoft.ocpp.central.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.StringUtils;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralUpdateFirmwareRequest
{
    private String corpId;
    private String cpvendor;
    private String model;
    private String fmwver;
    private String location;
    private String regUserNo;
    private ZonedDateTime uptReqDttm;
    private List<Payload> payload;

    public String getFilename()
    {
        if(StringUtils.hasText(location))
        {
            return location.substring(location.lastIndexOf("/")+1);
        }

        return null;
    }

    public String getPath()
    {
        if(StringUtils.hasText(location))
        {
            return location.substring(0, location.lastIndexOf("/")+1);
        }

        return null;
    }

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

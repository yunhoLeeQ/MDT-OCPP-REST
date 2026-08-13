package com.bnlsoft.ocpp.central.vo;

import com.bnlsoft.ocpp.rest.ms_database.dto.domain.ControlDivCode;
import com.bnlsoft.ocpp.rest.ms_database.dto.domain.ExcnDivCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper=false)
public class CentralChangeAvailiabilityRequest
{
    private String corpId;
    private String cnnctrId;
    private String regUserNo;
    private ControlDivCode cntrlDivCd;
    private ExcnDivCode excnDivCd;
    private ZonedDateTime cntrlExcnDttm;
    private List<Payload> payload;

    @Data
    public static class Payload
    {
        private String rechgstId;
        private String rechgrId;
        private Integer reservationId;
        private String wsResponseCode;
        private Object wsResponseMessage;
    }
}

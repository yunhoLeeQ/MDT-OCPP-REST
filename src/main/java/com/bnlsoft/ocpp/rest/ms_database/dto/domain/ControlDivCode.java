package com.bnlsoft.ocpp.rest.ms_database.dto.domain;

/** 제어구분 : 운영중지(INOPERATIVE), 운영재개(OPERATIVE), 일시정지(PAUSE), 충전재개(RESTART), 점검중(MAINTENANCE), 점검완료(MANAGECOMPLETE),리셋(RESET) */
public enum ControlDivCode
{
    INOPERATIVE,OPERATIVE,PAUSE,RESTART,MAINTENANCE,MANAGECOMPLETE,RESET,
    Inoperative,Operative,Pause,Restart,Maintenance,Managecomplete,Reset;

    public ControlDivCode toCamelCaseElement()
    {
        String name = name().toLowerCase();
        name = name.substring(0,1).toUpperCase() + name.substring(1);
        return valueOf(name);
    }
}

package com.bnlsoft.ocpp.rest.ms_database.dto.domain;

import java.util.Arrays;

/** 실행구분 : 리셋모드(HARD), 리셋모드(SOFT) , 즉시(INSTANT), 예약(RESERVATION) */
public enum ExcnDivCode
{
    HARD,SOFT,INSTANT,RESERVATION,
    Hard,Soft,Instant,Reservation;

    public ExcnDivCode toCamelCaseElement()
    {
        String name = name().toLowerCase();
        name = name.substring(0,1).toUpperCase() + name.substring(1);
        return valueOf(name);
    }

    public boolean in(ExcnDivCode test, ExcnDivCode... aspect)
    {
        return Arrays.stream(aspect).anyMatch( e -> e == test);
    }
}

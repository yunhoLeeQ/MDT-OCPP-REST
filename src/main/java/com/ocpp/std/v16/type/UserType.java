package com.ocpp.std.v16.type;

import org.springframework.util.StringUtils;

import java.util.Arrays;

/** 사용자유형[C법인,M회원,N비회원,K비회원(환경부)] */
public enum UserType
{
    C, M, N, K;

    public static UserType idTagOf(String idTag)
    {
        if(!StringUtils.hasText(idTag))
            return null;
        return Arrays.stream(values())
                .filter( e -> idTag.startsWith(e.name()))
                .findFirst()
                .orElse(null);
    }
}

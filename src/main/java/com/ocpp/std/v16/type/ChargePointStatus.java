package com.ocpp.std.v16.type;

/**
 *  환경부 충전기 상태 코드
 *
 *  0   :   알 수 없음
 *  1   :   통신이상
 *  2   :   충전대기
 *  3   :   충전중
 *  4   :   운영중지
 *  5   :   점검중
 *  6   :   예약중
 *  9   :   상태미확인
 *
 * 현재 임시 방편으로 ins에 b1, f1만 할당하기 위해 b1, f1값으로 대치
 *
 */

public enum ChargePointStatus {
    Available("b1"),// 환경부 충전기 상태코드 "2" 충전대기
    Preparing("b1"),
    Charging("f1"),
    SuspendedEVSE(""),
    SuspendedEV(""),
    Finishing("b1"),
    Reserved(""),
    Unavailable(""),
    Faulted(""),

    //모던텍 추가 -제준서작성-
    Pause(""), // 일시정지
    Maintenance(""); // 점검중

    private final String state;

    ChargePointStatus(String state) {
        this.state = state;
    }

    public String getState() {
        return state;
    }

}
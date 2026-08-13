package com.bnlsoft.ocpp.rest.mog_database.dto.domain;

public enum BusinessId {
    NONE(0), ME(1), CV(2), PI(3), HE(4), PW(5), EV(6), GN(7), KT(8), JE(9), JJ(10),
    YY(11), JU(12), IK(13), GP(14), JD(15), SJ(16), SN(17), HL(18), KO(19), BN(20),
    EK(21), EH(22), SM(23), MT(24), SR(25), PL(26), KS(27), SB(28), JC(29), EZ(30),
    SK(31), KC(32), LD(33), SG(34), SF(35), HD(36), SS(37), ST(38), KL(39), BT(40),
    CB(41), TL(42), SP(43), KU(44), MA(45), S1(46), HB(47), NB(48), E0(49), EG(50),
    KI(51), JH(52), SA(53), EM(54), CU(55), TD(56), EN(57), JT(58), MO(59), KE(60),
    EP(61), HM(62), OB(63), SE(64), KP(65), RE(66), LH(67), GS(68), DG(69);


    private final int value;

    private BusinessId(int value) {
        this.value = value;
    }

    public int getValue() {
        return this.value;
    }

    public static BusinessId fromBusinessId(String str) {
        for(BusinessId businessId: BusinessId.values()) {
            if (businessId.name().equals(str)) {
                return businessId;
            }
        }
        return NONE;
    }

    public static int toBusinessCode(String businessId) {
        BusinessId id = fromBusinessId(businessId);
        return id.getValue();
    }
}
package com.ocpp.std.v16.type;


// OCPP 2.1 Reason
public enum ChargeFinishType  {
    CHARGE_FINISH_TYPE_DEAUTHORIZED(10),
    CHARGE_FINISH_TYPE_EMERGENCYSTOP(11),
    CHARGE_FINISH_TYPE_ENERGYLIMITREACHED(12),
    CHARGE_FINISH_TYPE_EVDISCONNECTED(13),
    CHARGE_FINISH_TYPE_GROUNDFAULT(14),
    CHARGE_FINISH_TYPE_IMMEDIATERESET(15),
    CHARGE_FINISH_TYPE_LOCAL(16),
    CHARGE_FINISH_TYPE_LOCALOUTOFCREDIT(17),
    CHARGE_FINISH_TYPE_MASTERPASS(18),
    CHARGE_FINISH_TYPE_OTHER(19),
    CHARGE_FINISH_TYPE_OVERCURRENTFAULT(20),
    CHARGE_FINISH_TYPE_POWERLOSS(21),
    CHARGE_FINISH_TYPE_POWERQUALITY(22),
    CHARGE_FINISH_TYPE_REBOOT(23),
    CHARGE_FINISH_TYPE_REMOTE(24),
    CHARGE_FINISH_TYPE_SOCLIMITREACHED(25),
    CHARGE_FINISH_TYPE_STOPPEDBYEV(26),
    CHARGE_FINISH_TYPE_TIMELIMITREACHED(27),
    CHARGE_FINISH_TYPE_TIMEOUT(28),
    CHARGE_FINISH_TYPE_REQENERGYTRANSFERREJECTED(29);

    private final int code;

    ChargeFinishType (int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static ChargeFinishType  fromReason(String reason) {
        if (reason == null) return null;
        String formatted = "CHARGE_FINISH_TYPE_" + reason.toUpperCase();
        for (ChargeFinishType  type : values()) {
            if (type.name().equals(formatted)) {
                return type;
            }
        }
        return null;
    }
}

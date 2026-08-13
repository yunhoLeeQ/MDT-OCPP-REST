package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class BootNotificationRequest implements OcppReqMessage
{
    /**
     * 선택사항. 충전 포인트 내부의 충전소의 시리 얼 번호를 확인하는 값을 포함. 향후 버전에 서는 제거 될 부분.
     */
    private String chargeBoxSerialNumber;
    /**
     * 필수사항. 충전 포인트의 모델을 확인하는 값 을 포함.
     */
    private String chargePointModel;
    /**
     * 선택사항. 충전 포인트의 시리얼 번호를 확인 하는 값을 포함.
     */
    private String chargePointSerialNumber;
    /**
     * 필수사항. 충전 포인트의 밴더를 확인하는 값 을 포함.
     */
    private String chargePointVendor;
    /**
     * 선택사항. 충전 포인트의 펌웨어 버전을 포 함.
     */
    private String firmwareVersion;
    /**
     * 선택사항. 모뎀 SIM 카드의 ICCID를 포함.
     */
    private String iccid;
    /**
     * 선택사항. 모뎀 SIM 카드의 IMSI를 포함.
     */
    private String imsi;
    /**
     * 선택사항. 충전 포인트의 주전력량계의 시리 얼 번호를 포함.
     */
    private String meterSerialNumber;
    /**
     * 선택사항. 충전 포인트의 주전력량계의 타입 을 포함.
     */
    private String meterType;
}

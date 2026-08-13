package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;
import com.bnlsoft.ocpp.rest.vo.RestCallRequest;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import com.ocpp.std.v16.req.BootNotificationRequest;
import com.ocpp.std.v16.type.RegistrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import java.io.Serializable;
import java.time.ZonedDateTime;

/*
create table TB_BOOT_TR
(
    REG_DTTM    datetime    not null comment '등록일시',
    MODEL       varchar(20) not null comment '충전기모델 - BootNotification.req(chargePointModel)',
    CPVENDOR    varchar(20) not null comment '충전기밴더 - BootNotification.req(chargePointVendor)',
    RECHGST_ID  varchar(20) not null comment '충전소아이디 - BootNotification.req(chargeBoxSerialNumber)',
    RECHGR_ID   varchar(20) not null comment '충전기아이디 - BootNotification.req(chargePointSerialNumber)',
    FMW_VER     varchar(10) null comment '펌웨어버전 - BootNotification.req(firmwareVersion)',
    ICCID       varchar(20) null comment '모뎀SIM카드 ICCID - BootNotification.req(iccid)',
    IMSI        varchar(20) null comment '모뎀SIM카드 IMSI - BootNotification.req(imsi)',
    METER_SN    varchar(25) null comment '주전력량계시리얼번호 - BootNotification.req(meterSerialNumber)',
    METER_TYPE  varchar(25) null comment '주전력량계의 타입 - BootNotification.req(meterType)',
    STATUS      varchar(20) null comment '충전기 관제등록상태(ACCEPTED, PENDING, REJECTED) - BootNotification.conf(status)',
    CURRENTTIME datetime    null comment '현재시간 - BootNotification.conf(currnetTime)',
    `INTERVAL`  int(6)      null comment '요청주기 - BootNotification.conf(interval)',
    BOOTYN      char        null comment '부트여부',
    UUID        varchar(36) null comment 'OCPP메세지 유일번호',
    CORP_ID     varchar(20) not null comment '법인아이디',
    primary key (MODEL, CPVENDOR, RECHGST_ID, RECHGR_ID, REG_DTTM)
)
 */
/** 부트이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "TB_BOOT_TR")
public class BootTR
{
    public static BootTR reject(WSServerRequest wsReq, RestCallRequest<BootNotificationRequest> reqBody, CsmsBoot master)
    {
        BootNotificationRequest req = reqBody.getPayloadInstance(BootNotificationRequest.class);
        Key trKey = Key.builder()
                .cpvendor(req.getChargePointVendor())
                .model(req.getChargePointModel())
                .rechgrID(wsReq.getRechgrId())
                .rechgstID(wsReq.getRechgstId())            
                .regDttm(ServerConfig.now())
                .build();

        BootTR tr = new BootTR();
        tr.setKey(trKey);
        tr.setFmwVer(master.getFmwVer());
        tr.setIccid(master.getIccid());
        tr.setImsi(master.getImsi());
        tr.setMeterSn(master.getMeterSn());
        tr.setMeterType(master.getMeterType());
        tr.setStatus(RegistrationStatus.Rejected);
        tr.setCurrenttime(ServerConfig.now());
        tr.setInterval(master.getInterval());
        tr.setBootyn(tr.getStatus().equals(RegistrationStatus.Accepted) ? "Y" : "N");
        tr.setUuid(reqBody.getMsgId());
        tr.setCorpID("unknown");
        return tr;
    }

    @EmbeddedId
    private Key key;
    /** 펌웨어버전 */
    @Column(name = "FMW_VER")
    private String fmwVer;
    /** 모뎀SIM카드 ICCID */
    @Column(name = "ICCID")
    private String iccid;
    /** 모뎀SIM카드 IMSI */
    @Column(name = "IMSI")
    private String imsi;
    /** 주전력량계시리얼번호 */
    @Column(name = "METER_SN")
    private String meterSn;
    /** 주전력량계의 타입 */
    @Column(name = "METER_TYPE")
    private String meterType;
    /** 충전기 관제등록상태 */
    @Column(name = "STATUS")
    @Enumerated(EnumType.STRING)
    private RegistrationStatus status;
    /** 현재시간 */
    @Column(name = "CURRENTTIME")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime currenttime;
    /** 요청주기 */
    @Column(name = "\"INTERVAL\"")
    private Integer interval;
    /** 부트여부 */
    @Column(name = "BOOTYN")
    private String bootyn;
    /** OCPP메세지 유일번호 */
    @Column(name = "UUID")
    private String uuid;
    /** 법인아이디 */
    @Column(name = "CORP_ID")
    private String corpID;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 등록일시 */
        @Column(name = "REG_DTTM", nullable = false)
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime regDttm;
        /** 충전기모델 */
        @Column(name = "MODEL", nullable = false)
        private String model;
        /** 충전기밴더 */
        @Column(name = "CPVENDOR", nullable = false)
        private String cpvendor;
        /** 충전소아이디 */
        @Column(name = "RECHGST_ID", nullable = false)
        private String rechgstID;
        /** 충전기아이디 */
        @Column(name = "RECHGR_ID", nullable = false)
        private String rechgrID;
    }
}

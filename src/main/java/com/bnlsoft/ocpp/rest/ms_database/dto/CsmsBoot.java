package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.domain.YesOrNo;
import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;
import com.ocpp.std.v16.conf.BootNotificationConfirmation;
import com.ocpp.std.v16.type.AuthorizationData;
import com.ocpp.std.v16.type.AuthorizationStatus;
import com.ocpp.std.v16.type.IdTagInfo;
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
import javax.persistence.Transient;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/*
create table v_csms_boot
(
    MODEL                   varchar(20)              null comment '충전기모델 - BootNotification.req(chargePointModel)',
    CPVENDOR                varchar(20)              null comment '충전기제조사 - BootNotification.req(chargePointVendor)',
    `INTERVAL`              int(6)                   null comment '전송간격 - BootNotification.conf(interval)',
    CURRENTTIME             datetime                 not null comment '현재시간 - BootNotification.conf(currnetTime)',
    CORP_ID                 varchar(20)              not null comment '법인아이디',
    RECHGST_ID              varchar(20)              not null comment '충전소아이디 - BootNotification.req(chargeBoxSerialNumber)',
    RECHGR_ID               varchar(20)              not null comment '충전기아이디 - BootNotification.req(chargePointSerialNumber)',
    FMW_VER                 varchar(10)              null comment '펌웨어버전 - BootNotification.req(firmwareVersion)',
    METER_SN                varchar(20)              null comment '전력량계 시리얼번호 - BootNotification.req(meterSerialNumber)',
    METER_TYPE              varchar(20)              null comment '전력량계타입 - BootNotification.req(meterType)',
    METER_INTERVAL          int          default 60  null comment 'METER간격',
    CNTN_WAIT_HR            int(6)       default 60  null comment '연결대기시간',
    LOCAL_CERT_USE_YN       char         default 'Y' null comment '로컬인증사용여부',
    ICCID                   varchar(20)              null comment '모뎀SIM카드ICCID - BootNotification.req(iccid)',
    IMSI                    varchar(20)              null comment '모뎀SIM카드IMSI - BootNotification.req(imsi)',
    FULL_RECHG_AMT          varchar(?)               null comment '선결제금액'
    LINK_TRGT_YN            char         default 'Y' null comment '환경부연계대상여부'
    LINK_OPEN_YN            char         default 'Y' null comment '환경부공개여부'
    PERSON_UTZTN_LMT_YN     char         default 'Y' null comment '개인이용제한여부' 
    PERSON_UTZTN_LMT_HR     varchar(10)              null comment '개인이용제한시간' 
)
 */
/** 관제서버 충전기 마스터 before : TB_CSMS_BOOT */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "v_csms_boot")
public class CsmsBoot
{
    @Transient
    private String msgId;
    @EmbeddedId
    private Key key;
    /** 충전기모델 */
    @Column(name = "MODEL")
    private String model;
    /** 충전기제조사 */
    @Column(name = "CPVENDOR")
    private String cpvendor;
    /** 전송간격 */
    @Column(name = "\"INTERVAL\"")
    private Integer interval;
    /** 현재시간 */
    @Column(name = "CURRENTTIME", nullable = false)
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime currenttime;
    /** 펌웨어버전 */
    @Column(name = "FMW_VER")
    private String fmwVer;
    /** 전력량계 시리얼번호 */
    @Column(name = "METER_SN")
    private String meterSn;
    /** 전력량계타입 */
    @Column(name = "METER_TYPE")
    private String meterType;
    /** METER간격 */
    @Column(name = "METER_INTERVAL")
    private Integer meterInterval;
    /** 연결대기시간 */
    @Column(name = "CNTN_WAIT_HR")
    private Integer cntnWaitHr;
    /** 로컬인증사용여부 */
    @Column(name = "LOCAL_CERT_USE_YN")
    @Enumerated(EnumType.STRING)
    private YesOrNo localCertUseYn;
    /** 모뎀SIM카드ICCID */
    @Column(name = "ICCID")
    private String iccid;
    /** 모뎀SIM카드IMSI */
    @Column(name = "IMSI")
    private String imsi;
    /** 선결제금액설정 */
    @Column(name = "FULL_RECHG_AMT")
    private Integer fullRechgAmt;
    /** 환경부 연계 대상 여부 */
    @Column(name = "LINK_TRGT_YN")
    private String linkTrgtYn;
    /** 환경부 공개 여부 */
    @Column(name = "LINK_OPEN_YN")
    private String linkOpenYn;
    /** 개인 이용 제한 여부 */
    @Column(name = "PERSON_UTZTN_LMT_YN")
    private String personUtztnLmtYn;
    /** 개인 이용 제한 시간 */
    @Column(name = "PERSON_UTZTN_LMT_HR")
    private String personUtztnLmtHr;


    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 법인아이디 */
        @Column(name = "CORP_ID", nullable = false)
        private String corpID;
        /** 충전소아이디 */
        @Column(name = "RECHGST_ID", nullable = false)
        private String rechgstID;
        /** 충전기아이디 */
        @Column(name = "RECHGR_ID", nullable = false)
        private String rechgrID;
    }
    public BootNotificationConfirmation rejectedToResponse()
    {
        BootNotificationConfirmation conf = new BootNotificationConfirmation();
        conf.setInterval(this.interval);
        conf.setCurrentTime(ServerConfig.now());
        conf.setStatus(RegistrationStatus.Rejected);
        return conf;
    }

    public CsmsBoot ocppMsgOf(String msgId)
    {
        this.setMsgId(msgId);
        return this;
    }
    
    public BootNotificationConfirmation toResponse()
    {
        BootNotificationConfirmation conf = new BootNotificationConfirmation();
        conf.setInterval(this.interval);
        conf.setCurrentTime(ServerConfig.now());
        conf.setStatus(RegistrationStatus.Accepted);
        return conf;
    }

    public BootTR toBootTR()
    {
        BootTR.Key trKey = BootTR.Key.builder()
                .cpvendor(getCpvendor())
                .model(getModel())
                .rechgrID(getKey().getRechgrID())
                .rechgstID(getKey().getRechgstID())
                .regDttm(ServerConfig.now())
                .build();

        BootTR tr = new BootTR();
        tr.setKey(trKey);
        tr.setFmwVer(getFmwVer());
        tr.setIccid(getIccid());
        tr.setImsi(getImsi());
        tr.setMeterSn(getMeterSn());
        tr.setMeterType(getMeterType());
        tr.setStatus(RegistrationStatus.Accepted);
        tr.setCurrenttime(ServerConfig.now());
        tr.setInterval(getInterval());
        tr.setBootyn(tr.getStatus().equals(RegistrationStatus.Accepted) ? "Y" : "N");
        tr.setUuid(getMsgId());
        tr.setCorpID(getKey().getCorpID());
        return tr;
    }
}

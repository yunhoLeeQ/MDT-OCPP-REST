package com.bnlsoft.ocpp.rest.ms_database.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;

import java.io.Serializable;
import java.time.ZonedDateTime;

/*
create table oper_rechg_mode_hist
(
    RFLT_DTTM    datetime    not null comment '반영일시
    CORP_ID      varchar(20) not null comment '법인아이디
    RECHGST_ID   varchar(20) not null comment '충전소아이디
    RECHGR_ID    varchar(20) not null comment '충전기아이디
    RECHG_AMT    int(3)      null comment     '충전량
    RECHG_ELEC   int(3)      null comment     '충전전력
    HH00         varchar(20) null comment     '0
    HH01         varchar(20) null comment     '1
    HH02         varchar(20) null comment     '2
    HH03         varchar(20) null comment     '3
    HH04         varchar(20) null comment     '4
    HH05         varchar(20) null comment     '5
    HH06         varchar(20) null comment     '6
    HH07         varchar(20) null comment     '7
    HH08         varchar(20) null comment     '8
    HH09         varchar(20) null comment     '9
    HH10         varchar(20) null comment     '10
    HH11         varchar(20) null comment     '11
    HH12         varchar(20) null comment     '12
    HH13         varchar(20) null comment     '13
    HH14         varchar(20) null comment     '14
    HH15         varchar(20) null comment     '15
    HH16         varchar(20) null comment     '16
    HH17         varchar(20) null comment     '17
    HH18         varchar(20) null comment     '18
    HH19         varchar(20) null comment     '19
    HH20         varchar(20) null comment     '20
    HH21         varchar(20) null comment     '21
    HH22         varchar(20) null comment     '22
    HH23         varchar(20) null comment     '23
    APLCN_RSLT   varchar(20) null comment     '적용결과
    REG_USER_NO  varchar(10) not null comment '등록사용자번호
    REG_DTTM     datetime    not null comment '등록일시
    PRCS_USER_NO varchar(10) not null comment '처리사용자번호
    PRCS_DTTM    datetime    not null comment '처리일시
    primary key (RFLT_DTTM, CORP_ID, RECHGST_ID, RECHGR_ID)
)
 */
/** 운영충전모드이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_rechg_mode_hist")
public class OperRechgModeHist
{
    @EmbeddedId
    private Key key;

    @Column( name = "UUID" )
    private String uuid;
    /** 충전량 */
    @Column( name = "RECHG_AMT" )
    private Integer rechgAmt;
    /** 충전전력 */
    @Column( name = "RECHG_ELEC" )
    private Integer rechgElec;
    /** 0 */
    @Column( name = "HH00" )
    private String hh00;
    /** 1 */
    @Column( name = "HH01" )
    private String hh01;
    /** 2 */
    @Column( name = "HH02" )
    private String hh02;
    /** 3 */
    @Column( name = "HH03" )
    private String hh03;
    /** 4 */
    @Column( name = "HH04" )
    private String hh04;
    /** 5 */
    @Column( name = "HH05" )
    private String hh05;
    /** 6 */
    @Column( name = "HH06" )
    private String hh06;
    /** 7 */
    @Column( name = "HH07" )
    private String hh07;
    /** 8 */
    @Column( name = "HH08" )
    private String hh08;
    /** 9 */
    @Column( name = "HH09" )
    private String hh09;
    /** 10 */
    @Column( name = "HH10" )
    private String hh10;
    /** 11 */
    @Column( name = "HH11" )
    private String hh11;
    /** 12 */
    @Column( name = "HH12" )
    private String hh12;
    /** 13 */
    @Column( name = "HH13" )
    private String hh13;
    /** 14 */
    @Column( name = "HH14" )
    private String hh14;
    /** 15 */
    @Column( name = "HH15" )
    private String hh15;
    /** 16 */
    @Column( name = "HH16" )
    private String hh16;
    /** 17 */
    @Column( name = "HH17" )
    private String hh17;
    /** 18 */
    @Column( name = "HH18" )
    private String hh18;
    /** 19 */
    @Column( name = "HH19" )
    private String hh19;
    /** 20 */
    @Column( name = "HH20" )
    private String hh20;
    /** 21 */
    @Column( name = "HH21" )
    private String hh21;
    /** 22 */
    @Column( name = "HH22" )
    private String hh22;
    /** 23 */
    @Column( name = "HH23" )
    private String hh23;
    /** 적용결과 */
    @Column( name = "APLCN_RSLT" )
    private String aplcnRslt;
    /** 등록사용자번호 */
    @Column( name = "REG_USER_NO", nullable = false )
    private String regUserNo;
    /** 등록일시 */
    @Column( name = "REG_DTTM", nullable = false )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** 처리사용자번호 */
    @Column( name = "PRCS_USER_NO", nullable = false )
    private String prcsUserNo;
    /** 처리일시 */
    @Column( name = "PRCS_DTTM", nullable = false )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime prcsDttm;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 반영일시 */
        @Column( name = "RFLT_DTTM", nullable = false )
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime rfltDttm;
        /** 법인아이디 */
        @Column( name = "CORP_ID", nullable = false )
        private String corpID;
        /** 충전소아이디 */
        @Column( name = "RECHGST_ID", nullable = false )
        private String rechgstID;
        /** 충전기아이디 */
        @Column( name = "RECHGR_ID", nullable = false )
        private String rechgrID;
        /** '커넥터아이디' */
        @Column( name = "CNNCTR_ID", nullable = false )
        private String cnnctrId;
    }
}

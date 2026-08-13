package com.bnlsoft.ocpp.rest.ms_database.dto;

import java.io.Serializable;
import java.time.ZonedDateTime;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
-- auto-generated definition
create table oper_rmt_start_hist
(
    RCPTN_DTTM      datetime    not null comment '수신일시',
    CNTRL_EXCN_DTTM datetime    not null comment '제어실행일시',
    REG_USER_NO     varchar(50) not null comment '등록사용자번호',
    CORP_ID         varchar(20) not null comment '법인아이디',
    RECHGST_ID      varchar(20) not null comment '충전소아이디',
    RECHGR_ID       varchar(20) not null comment '충전기아이디',
    CNNCTR_ID       varchar(20) not null comment '커넥터아이디',
    IDTAG           varchar(20) not null comment '승인식별자',
    TRN_ID          int(20) not null comment '충전이력아이디',
    RCPTN_STATUS    varchar(20) not null comment '수신상태',
    primary key (RCPTN_DTTM, CNTRL_EXCN_DTTM, REG_USER_NO, CORP_ID, RECHGST_ID, RECHGR_ID, CNNCTR_ID)
)
    comment '운영원격시작이력';

grant insert, select, update on table oper_rmt_start_hist to lselk_ocpp;
 */
/** 운영원격시작이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_rmt_start_hist")
public class OperRmtStartHist
{
    @EmbeddedId
    private Key key;

    /** 승인식별자 */
    @Column( name = "IDTAG")
    private String idTag;

    /** 충전이력아이디 */
    @Column( name = "TRN_ID")
    private Integer trnId;

    /** 수신상태 */
    @Column( name = "RCPTN_STATUS")
    private String rcptnStatus;

    /** OCPP메시지KEY */
    @Column( name = "UUID")
    private String uuid;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 제어실행일시 */
        @Column( name = "CNTRL_EXCN_DTTM")
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime cntrlExcnDttm;

        /** 등록사용자번호 */
        @Column( name = "REG_USER_NO")
        private String regUserNo;

        /** 법인아이디 */
        @Column( name = "CORP_ID")
        private String corpId;

        /** 충전소아이디 */
        @Column( name = "RECHGST_ID")
        private String rechgstId;

        /** 충전기아이디 */
        @Column( name = "RECHGR_ID")
        private String rechgrId;

        /** 커넥터아이디 */
        @Column( name = "CNNCTR_ID")
        private String cnnctrId;
    }
}

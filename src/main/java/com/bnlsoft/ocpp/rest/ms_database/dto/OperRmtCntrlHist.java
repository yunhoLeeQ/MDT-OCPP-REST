package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;
import com.ocpp.std.v16.type.AvailabilityStatus;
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
create table oper_rmt_cntrl_hist
(
    TRSM_DTTM       datetime    not null comment '전송일시 / 관제 -> REST
    CORP_ID         varchar(20) not null comment '법인아이디 / 관제 -> REST
    RECHGST_ID      varchar(20) not null comment '충전소아이디 / 관제 -> REST
    RECHGR_ID       varchar(20) not null comment '충전기아이디 / 관제 -> REST
    CNNCTR_ID       varchar(20) not null comment '커넥터아이디 - ChangeAvailability.req(connectorId) / 관제 -> REST
    UUID            varchar(36) not null comment 'OCPP 메시지 KEY
    CNTRL_DIV_CD    varchar(20) null comment     '제어구분( I-일시정지, P-충전재개, M-점검중, S-운영중지, O-운영재개)
    EXCN_DIV_CD     varchar(20) null comment     '실행구분( I-즉시, R-예약)
    CNTRL_EXCN_DTTM datetime    null comment     '제어실행일시
    CNTRL_RSLT      varchar(20) null comment     '제어명령결과
    REG_DTTM        datetime    null comment     '등록일시
    primary key (TRSM_DTTM, CORP_ID, RECHGST_ID, RECHGR_ID, CNNCTR_ID, UUID)
)
    comment '(기존TB_CHANGEAVAILABILITY_TR 테이블)
운영원격제어이력
ChangeAvailability.req
ChangeAvailability.conf
 */
/** 운영원격제어이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_rmt_cntrl_hist")
public class OperRmtCntrlHist
{
    @EmbeddedId
    private Key key;
    /** 제어구분( I-일시정지, P-충전재개, M-점검중, S-운영중지, O-운영재개) */
    @Column( name = "CNTRL_DIV_CD" )
    private String cntrlDivCd;
    /** 실행구분( I-즉시, R-예약) */
    @Column( name = "EXCN_DIV_CD" )
    private String excnDivCd;
    /** 제어실행일시 */
    @Column( name = "CNTRL_EXCN_DTTM" )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime cntrlExcnDttm;
    /** 제어명령결과 */
    @Column( name = "CNTRL_RSLT" )
    @Enumerated(EnumType.STRING)
    private AvailabilityStatus cntrlRslt;
    /** 등록사용자번호 */
    @Column(name="REG_USER_NO")
    private String regUserNo;
    /** 등록일시 */
    @Column( name = "REG_DTTM" )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** 처리사용자번호 */
    @Column(name="PRCS_USER_NO")
    private String prcsUserNo;
    /** 처리일시 */
    @Column(name="PRCS_DTTM")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime prcsDttm;
    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 전송일시 / 관제 -> REST */
        @Column( name = "TRSM_DTTM", nullable = false )
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime trsmDttm;
        /** 법인아이디 / 관제 -> REST */
        @Column( name = "CORP_ID", nullable = false )
        private String corpID;
        /** 충전소아이디 / 관제 -> REST */
        @Column( name = "RECHGST_ID", nullable = false )
        private String rechgstID;
        /** 충전기아이디 / 관제 -> REST */
        @Column( name = "RECHGR_ID", nullable = false )
        private String rechgrID;
        /** 커넥터아이디 - ChangeAvailability.req(connectorId) / 관제 -> REST */
        @Column( name = "CNNCTR_ID", nullable = false )
        private String cnnctrID;
        /** OCPP 메시지 KEY */
        @Column( name = "UUID", nullable = false )
        private String uuid;
    }
}

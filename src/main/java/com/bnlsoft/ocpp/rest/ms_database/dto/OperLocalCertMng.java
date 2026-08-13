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
create table oper_local_cert_mng
(
    CORP_ID          varchar(20)  not null comment '법인아이디 / 관제->REST
    RECHGST_ID       varchar(20)  not null comment '충전소아이디 / 관제->REST
    RECHGR_ID        varchar(20)  not null comment '충전기아이디 / 관제->REST
    UPT_DTTM         datetime     not null comment '업데이트요청일시 / 관제->REST
    CERT_STATUS      varchar(36)  null comment     '성공(S) 실패(F)
    CERT_RSLT        varchar(2000)  null comment     '승인식별자?-HMI or OCPP 서버로 보낼때 생성
    UUID             varchar(36)  null comment     '승인식별자?-HMI or OCPP 서버로 보낼때 생성
    primary key (CORP_ID, RECHGST_ID, RECHGR_ID)
)
    comment '(기존 TB_FIRMWARE_TR-펌웨어 업데이트 이력)
운영로컬인증관리
SendLocalList
/** 운영로컬인증관리 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_local_cert_mng")
public class OperLocalCertMng
{
    @EmbeddedId
    private Key key;
    /** 업데이트일시 */
    @Column(name="UPT_DTTM")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime uptDttm;
    /** 파일명 / 관제->REST */
    @Column( name = "CERT_STATUS" )
    private String certStatus;
    /** 파일경로 - updateFirmware.req(location) / 관제->REST */
    @Column( name = "CERT_RSLT" )
    private String certRslt;
    /** 승인식별자?-HMI or OCPP 서버로 보낼때 생성 */
    @Column( name = "UUID" )
    private String uuid;
    

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 법인아이디 / 관제->REST */
        @Column( name = "CORP_ID", nullable = false )
        private String corpId;
        /** 충전소아이디 / 관제->REST */
        @Column( name = "RECHGST_ID", nullable = false )
        private String rechgstId;
        /** 충전기아이디 / 관제->REST */
        @Column( name = "RECHGR_ID", nullable = false )
        private String rechgrId;
        /** 업데이트요청일시 / 관제->REST */
    }
}

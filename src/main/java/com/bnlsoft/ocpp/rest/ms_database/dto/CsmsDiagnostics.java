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
create table TB_CSMS_DIAGNOSTICS
(
    UUID               varchar(36) null comment 'OCPP 메시지 KEY',
    RECHGST_ID         varchar(50) null comment '충전소아이디',
    RECHGR_ID          varchar(50) null comment '충전기아이디',
    DIAGNOSTICS_DTTM   datetime    null comment '진단일시',
    DIAGNOSTICS_STATUS varchar(20) null comment '진단정보 업로드 상태',
    REG_DTTM           datetime    null comment '등록일시'
)
 */
/** 관제서버 충전기 상태진단 마스터 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "TB_CSMS_DIAGNOSTICS")
public class CsmsDiagnostics
{
    @EmbeddedId
    private Key key;
    /** OCPP 메시지 KEY */
    @Column( name = "UUID")
    private String uuid;
    /** 진단일시 */
    @Column( name = "DIAGNOSTICS_DTTM")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime diagnosticsDttm;
    /** 진단정보 업로드 상태 */
    @Column( name = "DIAGNOSTICS_STATUS")
    private String diagnosticsStatus;
    /** 등록일 */
    @Column( name = "REG_DTTM")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 충전소아이디 */
        @Column( name = "RECHGST_ID")
        private String rechgstID;
        /** 충전기아이디 */
        @Column( name = "RECHGR_ID")
        private String rechgrID;
    }

}

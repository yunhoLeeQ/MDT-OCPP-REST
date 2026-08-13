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
create table tb_diagnostics_tr
(
    UUID               varchar(36) null comment 'UUID
    RECHGST_ID         varchar(50) null comment '충전소아이디
    RECHGR_ID          varchar(50) null comment '충전기아이디
    DIAGNOSTICS_STATUS varchar(50) null comment '진단상태 - DiagnosticsStatusNotification.req(status)
    REG_DTTM           datetime    null comment '등록일시
)
    comment '충전기 상태진단 이력
DiagnosticsStatusNotification.req
DiagnosticsStatusNotification.conf'
 */
/** 충전기 상태진단 이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_diagnostics_tr")
public class DiagnosticsTR
{
    @EmbeddedId
    private Key key;
    /** UUID */
    @Column(name = "UUID")
    private String uuid;
    /** 진단상태 - DiagnosticsStatusNotification.req(status) */
    @Column(name = "DIAGNOSTICS_STATUS")
    private String diagnosticsStatus;
    /** 등록일시 */
    @Column(name = "REG_DTTM")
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
        @Column(name = "RECHGST_ID")
        private String rechgstID;
        /** 충전기아이디 */
        @Column(name = "RECHGR_ID")
        private String rechgrID;
    }
}

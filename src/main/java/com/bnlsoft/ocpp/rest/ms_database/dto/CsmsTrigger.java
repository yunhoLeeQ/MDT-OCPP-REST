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
create table TB_CSMS_TRIGGER
(
    RECHGST_ID  varchar(20) null comment '충전소아이디',
    RECHGR_ID   varchar(20) null comment '충전기아이디',
    CNNCTR_ID   varchar(10) null comment '커넥터아이디 - triggerMessage.req(connectorId)',
    REQ_TRG_MSG varchar(20) null comment '트리거메세지 구분 - triggerMessage.req(requestedMessage)',
    REG_DTTM    datetime    null comment '등록일자',
    UUID        varchar(36) null comment 'UUID'
)
 */
/** 관제서버 트리거 마스터 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "TB_CSMS_TRIGGER")
public class CsmsTrigger
{
    @EmbeddedId
    private Key key;
    /** 커넥터아이디 */
    @Column(name = "CNNCTR_ID")
    private String cnnctrID;
    /** 트리거메세지 */
    @Column(name = "REQ_TRG_MSG")
    private String reqTrgMsg;
    /** 등록일자 */
    @Column(name = "REG_DTTM")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** UUID */
    @Column(name = "UUID")
    private String uuid;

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

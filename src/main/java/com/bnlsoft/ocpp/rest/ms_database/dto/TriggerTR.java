package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.rest.ms_database.dto.domain.TriggerMessageStatus;
import com.bnlsoft.ocpp.rest.ms_database.dto.domain.TriggerRequestMessage;
import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;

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
create table tb_trigger_tr
(
    UUID                  varchar(36) null comment 'OCPP 메시지 KEY
    RECHGST_ID            varchar(20) null comment '충전소아이디
    RECHGR_ID             varchar(20) null comment '충전기아이디
    CONNECTOR_ID          varchar(10) null comment '커넥터아이디 - triggerMessage.req(connectorId)
    REQEUSTED_MESSAGE     varchar(30) null comment '요청트리거 - triggerMessage.req(requestedMessage)
    REG_DTTM              datetime    null comment '등록일시
    TRIGGER_REGDATE       datetime    null comment '트리거등록일시
    TRIGGER_STATUS        varchar(10) null comment '트리거상태 - triggerMessage.conf(status)
    TRIGGER_COMPLETE_DATE datetime    null comment '트리거완료일시
)
    comment '트리거 이력
triggerMessage.req
tirggerMessage.conf
 */
/** 트리거 이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_trigger_tr")
public class TriggerTR
{
    @EmbeddedId
    private Key key;
    /** OCPP 메시지 KEY */
    @Column( name = "UUID" )
    private String uuid;
    /** 등록일시 */
    @Column( name = "REG_DTTM" )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** 트리거등록일시 */
    @Column( name = "TRIGGER_REGDATE" )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime triggerRegdate;
    /** 트리거상태 - triggerMessage.conf(status) */
    @Column( name = "TRIGGER_STATUS" )
    @Enumerated(EnumType.STRING)
    private TriggerMessageStatus triggerStatus;
    /** 트리거완료일시 */
    @Column( name = "TRIGGER_COMPLETE_DATE" )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime triggerCompleteDate;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 충전소아이디 */
        @Column( name = "RECHGST_ID" )
        private String rechgstId;
        /** 충전기아이디 */
        @Column( name = "RECHGR_ID" )
        private String rechgrId;
        /** 커넥터아이디 - triggerMessage.req(connectorId) */
        @Column( name = "CONNECTOR_ID" )
        private String connectorId;
        /** 요청트리거 - triggerMessage.req(requestedMessage) */
        @Column( name = "REQEUSTED_MESSAGE" )
        @Enumerated(EnumType.STRING)
        private TriggerRequestMessage reqeustedMessage;
    }
}

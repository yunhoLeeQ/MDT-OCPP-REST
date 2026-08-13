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
create table tb_starttr_tr
(
    CNNCTR_ID       varchar(20)                          not null comment '커넥터아이디 - StartTransaction.req(ConnectorId)
    IDTAG           varchar(20)                          null comment     '승인 식별자 - StartTransaction.req(IDtag)
    METER_START     varchar(20)                          null comment     '메터시작값 - StartTransaction.req(meterstart)
    RESERVATION_ID  varchar(20)                          null comment     '예약아이디 - StartTransaction(reservationID)
    TRAN_START_DTTM datetime default current_timestamp() not null comment '트랜잭션 시작일시 - StartTransaction(timestamp)
    RECHGST_ID      varchar(20)                          not null comment '충전소아이디
    RECHGR_ID       varchar(20)                          not null comment '충전기아이디
    UUID            varchar(36)                          not null comment 'OCPP 메시지 KEY
    REG_DTTM        datetime                             null comment     '등록일시
    CORP_ID         varchar(20)                          null comment     '법인아이디
    TRAN_ID         int                                  null comment     '트랜젝션 아이디 별도 StartTransaction.conf(transactionID)
    USER_NO         varchar(10)                          null comment     '사용자번호
    TEL_NO          varchar(20)                          null comment     '휴대폰번호'
    primary key (UUID, TRAN_START_DTTM)
)
    comment 'StartTransaction 이력
StartTransaction.req
StartTransaction.conf
 */
/** StartTransaction 이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_starttr_tr")
public class StarttrTR
{
    @EmbeddedId
    private Key key;
    /** 커넥터아이디 - StartTransaction.req(ConnectorId) */
    @Column( name = "CNNCTR_ID", nullable = false )
    private String cnnctrId;
    /** 승인 식별자 - StartTransaction.req(IDtag) */
    @Column( name = "IDTAG" )
    private String idtag;
    /** 메터시작값 - StartTransaction.req(meterstart) */
    @Column( name = "METER_START" )
    private String meterStart;
    /** 예약아이디 - StartTransaction(reservationID) */
    @Column( name = "RESERVATION_ID" )
    private String reservationId;
    /** 충전소아이디 */
    @Column( name = "RECHGST_ID", nullable = false )
    private String rechgstID;
    /** 충전기아이디 */
    @Column( name = "RECHGR_ID", nullable = false )
    private String rechgrID;
    /** 등록일시 */
    @Column( name = "REG_DTTM" )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** 법인아이디 */
    @Column( name = "CORP_ID" )
    private String corpId;
    /** 트랜젝션 아이디 별도 StartTransaction.conf(transactionID) */
    @Column( name = "TRN_ID" )
    private Integer tranId;
    /** 사용자번호 */
    @Column( name = "USER_NO" )
    private String userNo;
    /** 휴대전화번호 */
    @Column( name = "TEL_NO" )
    private String telNo;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** OCPP 메시지 KEY */
        @Column( name = "UUID", nullable = false )
        private String uuid;
        /** 트랜잭션 시작일시 - StartTransaction(timestamp) */
        @Column( name = "TRAN_START_DTTM", nullable = false )
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime tranStartDttm;
    }
}

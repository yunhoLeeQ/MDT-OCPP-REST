package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;
import com.ocpp.std.v16.type.AuthorizationStatus;
import com.ocpp.std.v16.type.CertType;
import com.ocpp.std.v16.type.UserType;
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
create table TB_AUTH_TR
(
    CORP_ID      varchar(20) not null comment '법인아이디',
    RECHGST_ID   varchar(20) not null comment '충전소아이디',
    RECHGR_ID    varchar(20) not null comment '충전기아이디',
    REG_DTTM     datetime    not null comment '등록일자',
    USER_TYPE_CD varchar(20) null comment '사용자유형[C법인,M회원,N비회원,K비회원(환경부)]',
    CERT_TYPE    varchar(20) null comment '인증구분(VHRNO차량번호,RFID RFID, CRCD 신용카드등)',
    EXPIRED_DATE datetime    null comment '만료일자 - Authorize.conf(expiryDate)',
    UUID         varchar(36) null comment 'OCPP메시지KEY',
    IDTAG        varchar(20) null comment '승인식별자 - Authorize.req(idTag)',
    AUTH_STATUS  varchar(10) null comment '관제 승인여부 - Authorize.conf(status)',
    USER_NO      varchar(10) null comment '사용자번호',
    primary key (CORP_ID, RECHGST_ID, RECHGR_ID, REG_DTTM)
)
 */
/** 인증이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "TB_AUTH_TR")
public class AuthTR
{
    @EmbeddedId
    private Key key;
    /** 사용자유형 */
    @Column(name = "USER_TYPE_CD")
    @Enumerated(EnumType.STRING)
    private UserType userTypeCd;
    /** 인증구분 */
    @Column(name = "CERT_TYPE")
    @Enumerated(EnumType.STRING)
    private CertType certType;
    /** 만료일자 */
    @Column(name = "EXPIRED_DATE")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime expiredDate;
    /** OCPP메시지KEY */
    @Column(name = "UUID")
    private String uuid;
    /** 승인식별자 */
    @Column(name = "IDTAG")
    private String idtag;
    /** 관제 승인여부 */
    @Column(name = "AUTH_STATUS")
    @Enumerated(EnumType.STRING)
    private AuthorizationStatus authStatus;
    /** 사용자번호 */
    @Column(name = "USER_NO")
    private String userNO;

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
        /** 등록일자 */
        @Column(name = "REG_DTTM", nullable = false)
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime regDttm;
    }
}

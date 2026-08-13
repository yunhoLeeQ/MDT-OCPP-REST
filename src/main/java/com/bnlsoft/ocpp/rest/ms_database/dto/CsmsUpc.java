package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.rest.ms_database.dto.domain.UpcDivCode;
import com.bnlsoft.ocpp.rest.ms_database.DateConverter;
import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;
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
import java.util.Date;

/*
create table v_csms_upc
(
    RECHGST_ID    varchar(20)    not null comment '충전소아이디',
    RECHGR_ID     varchar(20)    not null comment '충전기아이디',
    CPVENDOR      varchar(20)    null comment '충전기제조사',
    HR            varchar()
    SLPRC_UPC     decimal(11, 2) null comment '판매단가',
    USER_TYPE_CD  varchar(20)    not null comment '사용자유형코드(C법인,M회원,N비회원,K비회원)',
    UPC_DIV_CD    varchar(20)    null comment '단가구분코드',
    REG_DTTM      datetime       not null comment '등록일시',
    RECHG_TYPE_CD varchar(20)    not null comment '충전타입코드',
    APPLY_DTTM    date           null comment '적용시작일자',
    CORP_ID       varchar(20)    not null comment '법인아이디',
    KEPCO_UPC     decimal(10, 2) null comment '매입단가'
)
    comment '관제서버 단가 마스터
DataTransfer.req (단가)
DataTransfer.conf (단가)
TB_CSMS_UNITPRICE';
 */
/** 관제서버 단가 마스터 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "v_csms_upc")
public class CsmsUpc
{
    @EmbeddedId
    private Key key;
    /** 충전기제조사 */
    @Column(name = "CPVENDOR")
    private String cpvendor;
    /** 판매단가 */
    @Column(name = "SLPRC_UPC")
    private Double slprcUpc;
    /** 시간별 */
    @Column(name = "HR")
    private String hr;
    /** 단가구분코드 */
    @Column(name = "UPC_DIV_CD")
    @Enumerated(EnumType.STRING)
    private UpcDivCode upcDivCd;
    /** 등록일시 */
    @Column(name = "REG_DTTM")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** 적용시작일자 */
    @Column(name = "APPLY_DTTM")
    @Convert( converter = DateConverter.class )
    private Date applyDttm;
    /** 매입단가 */
    @Column(name = "KEPCO_UPC")
    private Double kepcoUpc;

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
         /** 사용자유형코드(C법인,M회원,N비회원,K비회원) */
        @Column(name = "USER_TYPE_CD")
        @Enumerated(EnumType.STRING)
        private UserType userTypeCd;
         /** 충전타입코드 */
        @Column(name = "RECHG_TYPE_CD")
        private String rechgTypeCd;
        /** 법인아이디 */
        @Column(name = "CORP_ID")
        private String corpID;
    }
}

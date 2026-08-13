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
create table tb_dt_unitprice_tr
    RECHGST_ID     varchar(20)    not null comment '충전소아이디
    RECHGR_ID      varchar(20)    not null comment '충전기아이디
    CPVENDOR       varchar(20)    not null comment '공급업체식별자
    SLPRC_UPC      decimal(10, 2) null comment     '판매단가
    USER_TYPE_CD   varchar(20)    null comment     '사용자유형(C 법인, M회원, N 비회원, K 비회원(환경부)
    UPC_DIV_CD     varchar(20)    null comment     '단가구분(F 고정단가, C 변동단가 )
    REG_DTTM       datetime       not null comment '등록일시
    RECHG_TYPE_CD  varchar(20)    null comment     '단가유형(DC 급속, AC 완속)
    APPLY_DTTM     datetime       null comment     '적용일시
    APPLY_RESULT   varchar(20)    null comment     '적용결과 - DataTransfer.conf(status)
    UUID           varchar(36)    null comment     'OCPP 메시지 KEY
    CORP_ID        varchar(20)    null comment     '법인아이디
    CRTR_UNITPRICE decimal(10, 2) null comment     '계약단가
    primary key (RECHGST_ID, RECHGR_ID, CPVENDOR, REG_DTTM)
)
 comment '단가전송 DataTransfer 이력';
 */
/** 단가전송 DataTransfer 이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_dt_unitprice_tr")
public class DTUnitpriceTR
{
    @EmbeddedId
    private Key key;
    /** 판매단가 */
    @Column(name = "SLPRC_UPC")
    private Double slprcUpc;
    /** 사용자유형(C 법인, M회원, N 비회원, K 비회원(환경부) */
    @Column(name = "USER_TYPE_CD")
    @Enumerated(EnumType.STRING)
    private UserType userTypeCd;
    /** 단가구분(F 고정단가, C 변동단가 ) */
    @Column(name = "UPC_DIV_CD")
    @Enumerated(EnumType.STRING)
    private UpcDivCode upcDivCd;
    /** 단가유형(DC 급속, AC 완속) */
    @Column(name = "RECHG_TYPE_CD")
    private String rechgTypeCd;
    /** 적용일시 */
    @Column(name = "APPLY_DTTM")
    @Convert( converter = DateConverter.class )
    private Date applyDttm;
    /** 적용결과 - DataTransfer.conf(status) */
    @Column(name = "APPLY_RESULT")
    private String applyResult;
    /** OCPP 메시지 KEY */
    @Column(name = "UUID")
    private String uuid;
    /** 법인아이디 */
    @Column(name = "CORP_ID")
    private String corpID;
    /** 계약단가 */
    @Column(name = "CRTR_UNITPRICE")
    private Double crtrUnitprice;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 충전소아이디 */
        @Column(name = "RECHGST_ID", nullable = false)
        private String rechgstID;
        /** 충전기아이디 */
        @Column(name = "RECHGR_ID", nullable = false)
        private String rechgrID;
        /** 공급업체식별자 */
        @Column(name = "CPVENDOR", nullable = false)
        private String cpvendor;
        /** 등록일시 */
        @Column(name = "REG_DTTM", nullable = false)
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime regDttm;
    }
}

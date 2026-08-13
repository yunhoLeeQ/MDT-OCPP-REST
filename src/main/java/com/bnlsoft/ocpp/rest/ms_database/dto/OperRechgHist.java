package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.rest.ms_database.dto.domain.UpcDivCode;
import com.bnlsoft.ocpp.rest.ms_database.dto.domain.YesOrNo;
import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;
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
create table oper_rechg_hist
(
    CORP_ID           varchar(20)                          not null comment '법인아이디
    RECHGST_ID        varchar(20)                          not null comment '충전소아이디
    RECHGR_ID         varchar(20)                          not null comment '충전기아이디
    CNNCTR_ID         varchar(20)                          not null comment '커넥터아이디
    RECHG_START_DTTM  datetime                             not null comment '충전시작일시
    RECHG_END_DTTM    datetime                             null comment     '충전종료일시 - StopTransaction(Timestamp)
    USER_TYPE_CD      varchar(20)                          null comment     '사용자유형코드
    USER_NO           varchar(10)                          null comment     '사용자번호
    UPC_DIV_CD        varchar(20)                          null comment     '단가구분코드
    CERT_TYPE         varchar(20)                          null comment     '인증유형
    RECHG_WH          decimal(10, 3)                       null comment     '최종충전전력량
    RECHG_AMT         decimal(10, 3)                       null comment     '충전금액
    PRCHS_AMT         decimal(10, 3)                       null comment     '매입금액
    STLM_MNG_NO       varchar(50)                          null comment     '결제관리번호
    CLCLN_YN          char     default 'N'                 null comment     '정산여부
    TRN_ID            int                                  null comment     '충전이력ID - StopTransaction(transactionID)
    IDTAG             varchar(20)                          null comment     '승인식별자 - StopTransaction.req(idtag)
    TOT_WH            decimal(10, 3)                       null comment     '종료시점 누적전력량 - StopTransaction.req(Meterstop)
    STOP_CODE         varchar(20)                          null comment     '중지코드 - StopTransaction(Reason)
    RECHG_HR          varchar(20)                          null comment     '충전시간
    UUID              varchar(36)                          null comment     'OCPP 메시지 KEY
    RECHG_STOP_STATUS varchar(20)                          null comment     '충전종료처리완료여부
    BTR_RM            int                                  null comment     '종료시점 배터리잔량 SOC
    REG_USER_NO       varchar(10)                          not null comment '등록사용자번호
    REG_DTTM          datetime default current_timestamp() not null comment '등록일시
    PRCS_USER_NO      varchar(10)                          not null comment '처리사용자번호
    PRCS_DTTM         datetime default current_timestamp() not null comment '처리일시
    primary key (RECHGST_ID, RECHGR_ID, CNNCTR_ID, CORP_ID, RECHG_START_DTTM)
)
    comment '(기존 TB_CHARGING_STOP_TR-충전종료이력)
운영충전이력
StopTransaction.req
StopTransaction.conf
 */
/** 운영충전이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_rechg_hist")
public class OperRechgHist
{
    @EmbeddedId
    private Key key;
    /** 충전종료일시 - StopTransaction(Timestamp) */
    @Column( name = "RECHG_END_DTTM" )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime rechgEndDttm;
    /** 사용자유형코드 */
    @Column( name = "USER_TYPE_CD" )
    @Enumerated(EnumType.STRING)
    private UserType userTypeCd;
    /** 사용자번호 */
    @Column( name = "USER_NO" )
    private String userNo;
    /** 단가구분코드 */
    @Column( name = "UPC_DIV_CD" )
    @Enumerated(EnumType.STRING)
    private UpcDivCode upcDivCd;
    /** 인증유형 */
    @Column( name = "CERT_TYPE" )
    @Enumerated(EnumType.STRING)
    private CertType certType;
    /** 최종충전전력량 */
    @Column( name = "RECHG_WH" )
    private Double rechgWh;
    /** 충전금액 */
    @Column( name = "RECHG_AMT" )
    private Double rechgAmt;
    /** 매입금액 */
    @Column( name = "PRCHS_AMT" )
    private Double prchsAmt;
    /** 결제관리번호 */
    @Column( name = "STLM_MNG_NO" )
    private String stlmMngNo;
    /** 정산여부 */
    @Column( name = "CLCLN_YN" )
    @Enumerated(EnumType.STRING)
    private YesOrNo clclnYn;
    /** 충전이력ID - StopTransaction(transactionID) */
    @Column( name = "TRN_ID" )
    private Integer trnId;
    /** 승인식별자 - StopTransaction.req(idtag) */
    @Column( name = "IDTAG" )
    private String idtag;
    /** 종료시점 누적전력량 - StopTransaction.req(Meterstop) */
    @Column( name = "TOT_WH" )
    private Double totWh;
    /** 중지코드 - StopTransaction(Reason) */
    @Column( name = "STOP_CODE" )
    private String stopCode;
    /** 충전시간 */
    @Column( name = "RECHG_HR" )
    private String rechgHr;
    /** OCPP 메시지 KEY */
    @Column( name = "UUID" )
    private String uuid;
    /** 충전종료처리완료여부 */
    @Column( name = "RECHG_STOP_STATUS" )
    private String rechgStopStatus;
    /** 종료시점 배터리잔량 SOC */
    @Column( name = "BTR_RM" )
    private Float btrRm;
    /** 등록사용자번호 */
    @Column( name = "REG_USER_NO", nullable = false )
    private String regUserNo;
    /** 등록일시 */
    @Column( name = "REG_DTTM", nullable = false )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** 처리사용자번호 */
    @Column( name = "PRCS_USER_NO", nullable = false )
    private String prcsUserNo;
    /** 처리일시 */
    @Column( name = "PRCS_DTTM", nullable = false )
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime prcsDttm;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 법인아이디 */
        @Column( name = "CORP_ID", nullable = false )
        private String corpID;
        /** 충전소아이디 */
        @Column( name = "RECHGST_ID", nullable = false )
        private String rechgstID;
        /** 충전기아이디 */
        @Column( name = "RECHGR_ID", nullable = false )
        private String rechgrID;
        /** 커넥터아이디 */
        @Column( name = "CNNCTR_ID", nullable = false )
        private String cnnctrID;
        /** 충전시작일시 */
        @Column( name = "RECHG_START_DTTM", nullable = false )
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime rechgStartDttm;
    }
}

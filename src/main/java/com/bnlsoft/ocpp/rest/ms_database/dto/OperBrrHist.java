package com.bnlsoft.ocpp.rest.ms_database.dto;

import java.io.Serializable;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;
import com.ocpp.std.v16.req.StatusNotificationRequest;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
create table oper_brr_hist
(
    OCRN_DTTM     datetime      not null comment '발생일시 - StatusNotification.req(timestamp)
    CORP_ID       varchar(20)   not null comment '법인아이디
    RECHGST_ID    varchar(20)   not null comment '충전소아이디
    RECHGR_ID     varchar(20)   not null comment '충전기아이디
    CNNCTR_ID     varchar(20)   not null comment '커넥터아이디 -StatusNotification.req(ConnectorID)
    CNNCTR_TYPE   varchar(20)   null comment     '커넥터타입
    BRR_CD        varchar(20)   null comment     '에러코드 - StatusNotification.req(errorcode)
    VENDOR_BRR_CD varchar(20)   null comment     '제조사장애코드
    ACTN_CONT     varchar(2000) null comment     '조치내용
    PIC_NM        varchar(200)  null comment     '담당자명
    ACTN_YN       char          null comment     '조치여부
    UUID          varchar(36)   null comment     'OCPP 메세지 KEY'
    REG_USER_NO   varchar(50)   not null comment '등록사용자번호
    REG_DTTM      datetime      not null comment '등록일시
    PRCS_USER_NO  varchar(50)   not null comment '처리사용자번호
    PRCS_DTTM     datetime      not null comment '처리일시
    primary key (RECHGST_ID, RECHGR_ID, OCRN_DTTM, CORP_ID, CNNCTR_ID)
)
    comment '상태 오류이력 (TB_STATUSERROR_TR) -> 운영장애이력
 */
/** 상태 오류이력 (TB_STATUSERROR_TR) -> 운영장애이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_brr_hist")
public class OperBrrHist implements Serializable
{

    public OperBrrHist(StatusNotificationRequest req, CsmsBoot boot)
    {
        this.key = Key.builder()
                .ocrnDttm(req.getTimestamp().withZoneSameLocal(ZoneId.of(ServerConfig.timeZone)))
                .corpID(boot.getKey().getCorpID())
                .rechgstID(boot.getKey().getRechgstID())
                .rechgrID(boot.getKey().getRechgrID())
                .cnnctrID("" + req.getConnectorId())
                .build();
        this.brrCd = Optional.ofNullable(req.getErrorCode()).map(e -> e.name().toUpperCase()).orElse("");
        this.vendorBrrCd = req.getVendorErrorCode();
        this.actnYn = "N";
        this.regUserNo = this.prcsUserNo = key.getRechgstID() + key.getRechgrID() + req.getConnectorId();
        this.regDttm = this.prcsDttm = ServerConfig.now();
    }

    @EmbeddedId
    private Key key;
    /** 커넥터타입 */
    @Column(name = "CNNCTR_TYPE")
    private String cnnctrType;
    /** 에러코드 - StatusNotification.req(errorcode) */
    @Column(name = "BRR_CD")
    private String brrCd;
    /** 제조사장애코드 */
    @Column(name = "VENDOR_BRR_CD")
    private String vendorBrrCd;
    /** 조치내용 */
    @Column(name = "ACTN_CONT")
    private String actnCont;
    /** 담당자명 */
    @Column(name = "PIC_NM")
    private String picNm;
    /** 조치여부 */
    @Column(name = "ACTN_YN")
    private String actnYn;
    /** OCPP 메세지 KEY */
    @Column( name = "UUID")
    private String uuid; 
    /** 등록사용자번호 */
    @Column(name = "REG_USER_NO", nullable = false)
    private String regUserNo;
    /** 등록일시 */
    @Column(name = "REG_DTTM", nullable = false)
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** 처리사용자번호 */
    @Column(name = "PRCS_USER_NO", nullable = false)
    private String prcsUserNo;
    /** 처리일시 */
    @Column(name = "PRCS_DTTM", nullable = false)
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime prcsDttm;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 발생일시 - StatusNotification.req(timestamp) */
        @Column(name = "OCRN_DTTM", nullable = false)
        @Convert( converter = ZonedDateTimeConverter.class )
        ZonedDateTime ocrnDttm;
        /** 법인아이디 */
        @Column(name = "CORP_ID", nullable = false)
        String corpID;
        /** 충전소아이디 */
        @Column(name = "RECHGST_ID", nullable = false)
        String rechgstID;
        /** 충전기아이디 */
        @Column(name = "RECHGR_ID", nullable = false)
        String rechgrID;
        /** 커넥터아이디 -StatusNotification.req(ConnectorID) */
        @Column(name = "CNNCTR_ID", nullable = false)
        String cnnctrID;
    }
}

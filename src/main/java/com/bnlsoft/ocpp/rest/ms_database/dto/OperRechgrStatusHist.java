package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;
import com.ocpp.std.v16.req.StatusNotificationRequest;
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
import java.io.Serializable;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

/*
create table oper_rechgr_status_hist
(
    RCPTN_DTTM        datetime                             not null comment '발생일시  - StatusNotification.req(timestamp)',
    CORP_ID           varchar(20)                          not null comment '법인아이디',
    RECHGST_ID        varchar(20)                          not null comment '층전소아이디',
    RECHGR_ID         varchar(20)                          not null comment '충전기아이디',
    CNNCTR_ID         varchar(20)                          not null comment '커넥터아이디 -StatusNotification.req(ConnectorID)',
    CMMNICT_STATUS_CD varchar(20)                          null comment     '통신상태코드',
    CRT_MODE_CD       varchar(20)                          null comment     '현재모드코드',
    RECHG_STATUS_CO   varchar(20)                          null comment     '충전상태코드',
    FMW_VER           varchar(10)                          null comment     '펌웨어버전', 
	FMW_STATUS_CD     varchar(20)                          null comment     '펌웨어진행상태 -FirmwareStatusNotification(status)',
    UUID              varchar(36)                          null comment     'OCPP 메세지 KEY',
    REG_USER_NO       varchar(10)                          not null comment '등록사용자번호',
    REG_DTTM          datetime default current_timestamp() not null comment '등록일시',
    PRCS_USER_NO      varchar(10)                          not null comment '처리사용자번호',
    PRCS_DTTM         datetime default current_timestamp() not null comment '처리일시',
    primary key (RECHGST_ID, RECHGR_ID, CNNCTR_ID, RCPTN_DTTM, CORP_ID)
)
    comment 'StatusNotification 상태지속 이력
StatusNotification.req
TB_STATUS_TR -> oper_rechgr_status_hist 운영충전기상태이력
 */
/** 상태지속 이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_rechgr_status_hist")
public class OperRechgrStatusHist
{

    public OperRechgrStatusHist(StatusNotificationRequest req, CsmsBoot boot)
    {
        this.key = Key.builder()
                .rcptnDttm(req.getTimestamp().withZoneSameLocal(ZoneId.of(ServerConfig.timeZone)))
                .corpId(boot.getKey().getCorpID())
                .rechgstId(boot.getKey().getRechgstID())
                .rechgrId(boot.getKey().getRechgrID())
                .cnnctrId(""+req.getConnectorId())
                .build();
        this.rechgStatusCd = Optional.ofNullable(req.getStatus()).map(e -> e.name().toUpperCase() ).orElse(null);
        this.regUserNo = this.prcsUserNo = boot.getKey().getRechgstID() + boot.getKey().getRechgrID() + req.getConnectorId();
        this.regDttm = this.prcsDttm = ServerConfig.now();
    }

    @EmbeddedId
    private Key key;
    /** 현재모드코드 */
    @Column( name = "CRT_MODE_CD" )
    private String crtModeCd;
    /** 상태코드 - StatusNotification.req(status) */
    @Column( name = "RECHG_STATUS_CD" )
    private String rechgStatusCd;
    /** 펌웨어버전 */
    @Column( name = "FMW_VER" )
    private String fmwVer;
    /** 펌웨어진행상태 - FirmwareStatusNotification.req(status) */
    @Column( name = "FMW_STATUS_CD" )
    private String fmwStatusCd;
    /** OCPP 메세지 KEY */
    @Column( name = "UUID")
    private String uuid; 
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
        /** 발생일시  - StatusNotification.req(timestamp) */
        @Column( name = "RCPTN_DTTM", nullable = false )
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime rcptnDttm;
        /** 법인아이디 */
        @Column( name = "CORP_ID", nullable = false )
        private String corpId;
        /** 충전소아이디 */
        @Column( name = "RECHGST_ID", nullable = false )
        private String rechgstId;
        /** 충전기아이디 */
        @Column( name = "RECHGR_ID", nullable = false )
        private String rechgrId;
        /** 커넥터아이디 - StatusNotification(ConnectorID) */
        @Column( name = "CNNCTR_ID", nullable = false )
        private String cnnctrId;
    }
}

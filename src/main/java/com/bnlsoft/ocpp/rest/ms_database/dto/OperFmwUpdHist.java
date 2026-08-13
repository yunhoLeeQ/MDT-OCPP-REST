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
create table oper_fmw_upt_hist
(
    CORP_ID          varchar(20)  not null comment '법인아이디 / 관제->REST
    RECHGST_ID       varchar(20)  not null comment '충전소아이디 / 관제->REST
    RECHGR_ID        varchar(20)  not null comment '충전기아이디 / 관제->REST
    UPT_REQ_DTTM     datetime     not null comment '업데이트요청일시 / 관제->REST
    CPVENDOR         varchar(20)  not null comment '충전기제조사 / 관제->REST
    MODEL            varchar(20)  not null comment '모델명 / 관제->REST
    FMW_VER          varchar(10)  not null comment '펌웨어버전 / 관제->REST
    FILE_NM          varchar(50)  null comment     '파일명 / 관제->REST
    FILE_PATH        varchar(200) null comment     '파일경로 - updateFirmware.req(location) / 관제->REST
    PRGRS_STATUS     varchar(20)  null comment     '진행상태 / HMI -> 관제
    DWNLD_CMPTN_DTTM datetime     null comment     '다운로드완료일시 / HMI -> 관제
    DWNLD_FAIL_DTTM  datetime     null comment     '다운로드실패일시 / HMI -> 관제
    INSTL_CMPTN_DTTM datetime     null comment     '인스톨완료일시 / HMI -> 관제
    INSTL_FAIL_DTTM  datetime     null comment     '인스톨실패일시 / HMI -> 관제
    UUID             varchar(36)  null comment     '승인식별자?-HMI or OCPP 서버로 보낼때 생성
    RETRIEVE_DATE    datetime     not null comment '충전포인트가 (새로운) 펌웨어를 회수해야하는 이후 날짜와 시간 - updateFirmware.req(retrieveDate) / 관제 -> REST
    primary key (CORP_ID, RECHGST_ID, RECHGR_ID, UPT_REQ_DTTM, CPVENDOR, MODEL, FMW_VER, RETRIEVE_DATE)
)
    comment '(기존 TB_FIRMWARE_TR-펌웨어 업데이트 이력)
운영펌웨어업데이트이력
updateFirmware.req
updateFirmware.conf'
 */
/** 운영펌웨어업데이트이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_fmw_upt_hist")
public class OperFmwUpdHist
{
    @EmbeddedId
    private Key key;
    /** 파일명 / 관제->REST */
    @Column( name = "FILE_NM" )
    private String fileNm;
    /** 파일경로 - updateFirmware.req(location) / 관제->REST */
    @Column( name = "FILE_PATH" )
    private String filePath;
    /** 승인식별자?-HMI or OCPP 서버로 보낼때 생성 */
    @Column( name = "UUID" )
    private String uuid;
    /** 등록사용자번호 */
    @Column(name="REG_USER_NO")
    private String regUserNo;
    /** 등록일시 */
    @Column(name="REG_DTTM")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regDttm;
    /** 처리사용자번호 */
    @Column(name="PRCS_USER_NO")
    private String prcsUserNo;
    /** 처리일시 */
    @Column(name="PRCS_DTTM")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime prcsDttm;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 법인아이디 / 관제->REST */
        @Column( name = "CORP_ID", nullable = false )
        private String corpID;
        /** 충전소아이디 / 관제->REST */
        @Column( name = "RECHGST_ID", nullable = false )
        private String rechgstID;
        /** 충전기아이디 / 관제->REST */
        @Column( name = "RECHGR_ID", nullable = false )
        private String rechgrID;
        /** 업데이트요청일시 / 관제->REST */
        @Column( name = "UPT_REQ_DTTM", nullable = false )
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime uptReqDttm;
        /** 충전기제조사 / 관제->REST */
        @Column( name = "CPVENDOR", nullable = false )
        private String cpvendor;
        /** 모델명 / 관제->REST */
        @Column( name = "MODEL", nullable = false )
        private String model;
        /** 펌웨어버전 / 관제->REST */
        @Column( name = "FMW_VER", nullable = false )
        private String fmwVer;
    }
}

package com.bnlsoft.ocpp.rest.ms_database.dto;

import java.io.Serializable;
import java.time.ZonedDateTime;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
create table TB_CSMS_FIRMWARE
(
    CORP_ID          varchar(20) null comment '법인아이디',
    RECHGST_ID       varchar(20) null comment '충전소아이디',
    RECHGR_ID        varchar(20) null comment '충전기아이디',
    UPT_REQ_DTTM     datetime    null comment '업데이트요청일시',
    CPVENDOR         varchar(20) null comment '충전기제조사',
    MODEL            varchar(20) null comment '모델명',
    FMW_VER          varchar(20) null comment '펌웨어버전',
    FILE_NM          varchar(20) null comment '파일명',
    FILE_PATH        varchar(20) null comment '파일경로',
    PRGRS_STATUS     varchar(20) null comment '진행상태',
    DWNLD_CMPTN_DTTM varchar(20) null comment '다운로드완료일시',
    DWNLD_FAIL_DTTM  varchar(20) null comment '다운로드실패일시',
    INSTL_CMPTN_DTTM varchar(20) null comment '인스톨완료일시',
    INSTL_FAIL_DTTM  varchar(20) null comment '인스톨실패일시',
    REG_USER_NO      varchar(50) null comment '등록사용자번호',
    REG_DTTM         datetime    null comment '등록일시',
    PRCS_USER_NO     varchar(50) null comment '처리사용자번호',
    PRCS_DTTM        datetime    null comment '처리일시',
    UUID             varchar(36) null,
    RETRIEVEDATA     datetime    null comment '펌웨어를 회수해야하는 날짜',
    REGDATE          datetime    null comment '등록일자',
    RETRIES          int         null comment '펌웨어 다운로드 시도 횟수'
)
 */
/** 관제서버 펌웨어 마스터 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "TB_CSMS_FIRMWARE")
public class CsmsFirmware
{
    @EmbeddedId
    private Key key;
    /** 펌웨어버전 */
    @Column(name = "FMW_VER")
    private String fmwVer;
    /** 파일명 */
    @Column(name = "FILE_NM")
    private String fileNm;
    /** 파일경로 */
    @Column(name = "FILE_PATH")
    private String filePath;
    /** 진행상태 */
    @Column(name = "PRGRS_STATUS")
    private String prgrsStatus;
    /** 다운로드완료일시 */
    @Column(name = "DWNLD_CMPTN_DTTM")
    private String dwnldCmptnDttm;
    /** 다운로드실패일시 */
    @Column(name = "DWNLD_FAIL_DTTM")
    private String dwnldFailDttm;
    /** 인스톨완료일시 */
    @Column(name = "INSTL_CMPTN_DTTM")
    private String instlCmptnDttm;
    /** 인스톨실패일시 */
    @Column(name = "INSTL_FAIL_DTTM")
    private String instlFailDttm;
    /** 등록사용자번호 */
    @Column(name = "REG_USER_NO")
    private String regUserNo;
    /** 등록일시 */
    @Column(name = "REG_DTTM")
    private String regDttm;
    /** 처리사용자번호 */
    @Column(name = "PRCS_USER_NO")
    private String prcsUserNo;
    /** 처리일시 */
    @Column(name = "PRCS_DTTM")
    private String prcsDttm;
    @Column(name = "UUID")
    private String uuid;
    /** 펌웨어를 회수해야하는 날짜 */
    @Column(name = "RETRIEVEDATA")
    private String retrievedata;
    /** 등록일자 */
    @Column(name = "REGDATE")
    @Convert( converter = ZonedDateTimeConverter.class )
    private ZonedDateTime regdate;
    /** 펌웨어 다운로드 시도 횟수 */
    @Column(name = "RETRIES")
    private Integer retires;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 법인아이디 */
        @Column(name = "CORP_ID")
        private String corpID;
        /** 충전소아이디 */
        @Column(name = "RECHGST_ID")
        private String rechgstID;
        /** 충전기아이디 */
        @Column(name = "RECHGR_ID")
        private String rechgrID;
        /** 업데이트요청일시 */
        @Column(name = "UPT_REQ_DTTM")
        private String uptReqDttm;
        /** 충전기제조사 */
        @Column(name = "CPVENDOR")
        private String cpvendor;
        /** 모델명 */
        @Column(name = "MODEL")
        private String model;
    }
}

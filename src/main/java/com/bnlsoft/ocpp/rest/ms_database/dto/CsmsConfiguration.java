package com.bnlsoft.ocpp.rest.ms_database.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;
import java.io.Serializable;

/*
create table TB_CSMS_CONFIGURATION
(
    RECHGST_ID varchar(20)  null comment '충전소아이디',
    RECHGR_ID  varchar(20)  null comment '충전기아이디',
    CONFIG_KEY varchar(255) null comment '요청키값'
)
 */
/** 관제서버 충전기환경설정 마스터 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "TB_CSMS_CONFIGURATION")
public class CsmsConfiguration
{
    @EmbeddedId
    private Key key;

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
        /** 요청키값 */
        @Column(name = "CONFIG_KEY")
        private String configKey;
    }
}

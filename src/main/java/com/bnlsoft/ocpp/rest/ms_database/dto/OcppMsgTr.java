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

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_brr_hist")
public class OcppMsgTr
{
    @EmbeddedId
    private Key key;

    /** 2:송신, 3:수신 */
    @Column(name = "LOG_TYPE")
    private String type;
    /** 메세지명 */
    @Column(name = "LOG_MSG_NAME")
    private String msgName;
    /** msg payload */
    @Column(name = "LOG_PAYLOAD")
    private String payload;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 로그등록일 */
        @Column(name = "LOG_DATE")
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime date;
        /** 메세지 UUID */
        @Column(name = "LOG_UUID")
        private String uuid;
    }
}

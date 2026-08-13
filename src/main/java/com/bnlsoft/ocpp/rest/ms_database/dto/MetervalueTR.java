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
create table tb_metervalue_tr
(
    MEASURE_TIME       datetime     null comment '측정시간',
    MEASURE_SAMPLEDATA varchar(255) null comment '측정값[Samplevalue]'
)
comment '미터벨류 테이블';
 */
/** 미터벨류 테이블 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_metervalue_tr")
public class MetervalueTR
{
    @EmbeddedId
    private Key key;
    @Column(name = "MEASURE_SAMPLEDATA")
    private String measureSampledata;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        @Column(name = "MEASURE_TIME")
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime measureTime;
    }
}

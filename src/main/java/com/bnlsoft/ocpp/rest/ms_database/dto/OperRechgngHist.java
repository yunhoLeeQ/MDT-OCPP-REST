package com.bnlsoft.ocpp.rest.ms_database.dto;

import java.io.Serializable;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.bnlsoft.ocpp.central.vo.type.DataTransferMeterValuesModel;
import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
create table oper_rechgng_hist
(
    REG_DTTM   datetime       not null comment  등록일시
    CORP_ID    varchar(20)    not null comment  법인아이디
    RECHGST_ID varchar(20)    not null comment  충전소아이디
    RECHGR_ID  varchar(20)    not null comment  충전기아이디
    CNNCTR_ID  varchar(20)    not null comment  커넥터아이디
    ECU        float          null comment      전류
    POWER      float          null comment      전력
    EPS        int            null comment      전압
    PRCHS_UPC  decimal(10, 3) null comment      매입단가
    SLPRC_UPC  decimal(10, 3) null comment      매출단가
    ACC_WH     decimal(10, 3) null comment      누적전력량
    USER_NO    varchar(10)    null comment      사용자번호
    MSRMT_HR   varchar(20)    null comment      측정시간
    REMN_HR    varchar(20)    null comment      잔여시간
    RECHG_HR   varchar(20)    null comment      충전시간
    BTR_RM     int            null comment      배터리잔량(SOC)
    TRN_ID     int            not null comment  충전이력ID
    IDTAG      varchar(20)    null comment      승인식별자
    UUID       varchar(36)    null comment      OCPP 메시지 KEY
    RECHG_WH   decimal(10, 3) null comment      충전전력량
    primary key (CNNCTR_ID, RECHGST_ID, RECHGR_ID, REG_DTTM, CORP_ID)
)
    comment '기존(TB_CHARGING_TR-충전중이력)
운영충전중이력
DataTransfer.req(metervalues)
DataTransfer.conf(metervalues)'
 */
/** 운영충전중이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_rechgng_hist")
public class OperRechgngHist
{

    public static Double totalRechgAmt(List<OperRechgngHist> list)
    {
        return list.stream()
            .map(OperRechgngHist::currentRechgAmt)
            .reduce(Double::sum)
            .orElse(0.0);
    }

    public static Double totalPrchsAmt(List<OperRechgngHist> list)
    {
        return list.stream()
                .map(OperRechgngHist::currentPrchsAmt)
                .reduce(Double::sum)
                .orElse(0.0);
    }
    public static Double totalRechgWh(List<OperRechgngHist> list)
    {
        return list.stream()
                .map(OperRechgngHist::getRechgWh)
                .reduce(Double::sum)
                .orElse(0.0);
    }
    public static OperRechgngHist newInstance(CsmsBoot master, DataTransferMeterValuesModel model, String userNo, Double slprcUpc)
    {
        OperRechgngHist.Key key = OperRechgngHist.Key.builder()
                .cnnctrID(model.getConnectorId())
                .corpID(master.getKey().getCorpID())
                .rechgrID(master.getKey().getRechgrID())
                .rechgstID(master.getKey().getRechgstID())
                .regDttm(model.getTimestamp().withZoneSameLocal(ZoneId.of(ServerConfig.timeZone)))
                .build();


        OperRechgngHist hist = new OperRechgngHist();
        hist.setKey(key);
        hist.setEcu(model.getEcu());
        hist.setPower(model.getPower());
        hist.setEps(model.getEps());
        // if(model.getSlprcUpc().doubleValue() != slprcUpc)
        //     hist.setSlprcUpc(slprcUpc);
        // else
        hist.setSlprcUpc(model.getSlprcUpc() != null ? model.getSlprcUpc().doubleValue() : 0.0);
        hist.setAccWh(model.getAccWh() != null ? model.getAccWh().doubleValue() : 0.0);
        hist.setUserNo(userNo);
        hist.setPrcsHr("" + model.getAccTickTime());
        hist.setUuid(master.getMsgId());
        hist.setRechgHr(model.getRechgHr().toString());
        hist.setBtrRm(model.getBtrRm());
        hist.setTrnId(model.getTransactionId());
        hist.setIdtag(model.getIdTag());
        hist.setPrchsUpc(model.getCrtrUpc());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        hist.setMsrmtHr("" + model.getTimestamp().format(formatter));
        hist.setRemnHr("" + model.getRemnHr());
        hist.setRechgWh(model.getAccTickWh());

        return hist;
    }

    @EmbeddedId
    private Key key;
    /** 전류 */
    @Column( name = "ECU" )
    private Float ecu;
    /** 전력 */
    @Column( name = "POWER" )
    private Float power;
    /** 전압 */
    @Column( name = "EPS" )
    private Integer eps;
    /** 매입단가 */
    @Column( name = "PRCHS_UPC" )
    private Double prchsUpc;
    /** 매출단가 */
    @Column( name = "SLPRC_UPC" )
    private Double slprcUpc;
    /** 누적전력량 */
    @Column( name = "ACC_WH" )
    private Double accWh;
    /** 사용자번호 */
    @Column( name = "USER_NO" )
    private String userNo;
    /** 측정시간 */
    @Column( name = "MSRMT_HR" )
    private String msrmtHr;
    /** 잔여시간 */
    @Column( name = "REMN_HR" )
    private String remnHr;
    /** 충전시간 */
    @Column( name = "RECHG_HR" )
    private String rechgHr;
    /** 배터리잔량(SOC) */
    @Column( name = "BTR_RM" )
    private Integer btrRm;
    /** 충전이력ID */
    @Column( name = "TRN_ID", nullable = false )
    private Integer trnId;
    /** 승인식별자 */
    @Column( name = "IDTAG" )
    private String idtag;
    /** OCPP 메시지 KEY */
    @Column( name = "UUID" )
    private String uuid;
    /** 충전전력량 */
    @Column( name = "RECHG_WH" )
    private Double rechgWh;
    /** 진행시간 */
    @Column( name = "PRCS_HR" )
    private String prcsHr;

    public Double getRechgWh() {
        return rechgWh;
    }

    public Double currentRechgAmt()
    {
        if (rechgWh == null || slprcUpc == null) return 0.0;
        return rechgWh * slprcUpc;
    }

    public Double currentPrchsAmt()
    {
        if (rechgWh == null || prchsUpc == null) return 0.0;
        return rechgWh * prchsUpc;
    }

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 등록일시 */
        @Column( name = "REG_DTTM", nullable = false )
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime regDttm;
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
    }
}

package com.bnlsoft.ocpp.rest.mog_database.dto;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import lombok.Data;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name="tb_unit_price_detail")
public class TbUnitPriceDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name ="UPD_IDX")
    private int updIdx;

    @Column(name ="UP_IDX")
    private int upIdx;

    @Column(name ="UPD_QUARTER")
    private int updQuarter;

    @Column(name ="UPD_HOUR")
    private int updHour;

    @Column(name = "UPD_DETAIL")
    private Double updDetail;

    @Column(name = "REG_USERID")
    private String regUserid;
    
    @Column(name = "REG_DT")
    private String regDt;

    @Column(name = "MOD_USERID")
    private String modUserid;

    @Column(name = "MOD_DT")
    private String modDt;
    

}

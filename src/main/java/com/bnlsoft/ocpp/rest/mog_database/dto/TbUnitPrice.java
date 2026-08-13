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
@Table(name="tb_unit_price")
public class TbUnitPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name ="UP_IDX")
    private int upIdx;

    @Column(name ="UP_NAME")
    private String upName;

    @Column(name ="UP_BASE")
    private int upBase;

    @Column(name = "COMPANY_NAME_KR")
    private String companyNameKr;

    @Column(name = "CHARGESTATION_NAME_KR")
    private String chargerstationNameKr;
    
    @Column(name = "REG_USERID")
    private String regUserid;

    @Column(name = "REG_DT")
    private String regDt;

    @Column(name = "MOD_USERID")
    private String modUserid;

    @Column(name = "MOD_DT")
    private String modDt;

    @Column(name = "id")
    private int id;

    @Column(name = "sid")
    private String sid;

    @Column(name = "companyid")
    private int companyid;
    

}

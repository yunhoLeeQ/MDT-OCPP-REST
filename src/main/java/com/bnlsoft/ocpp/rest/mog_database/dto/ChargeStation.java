package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;
import org.springframework.stereotype.Component;

import javax.persistence.*;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "chargestation")
public class ChargeStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name ="id")
    private int id;

    @Column(name ="sid")
    private String stationId;

    @Column(name ="em_sid")
    private String emSID;

    @Column(name ="companyid")
    private int companyID;

    @Column(name ="name_kr")
    private String nameKr;

    @Column(name ="name_en")
    private String nameEn;

    @Column(name ="zip_code")
    private String zipCode;

    @Column(name ="address")
    private String address;

    @Column(name ="address_en")
    private String addressEn;

    @Column(name ="rest_address")
    private String restAddress;

    @Column(name ="rest_address_en")
    private String restAddressEn;

    @Column(name ="latitude")
    private String latitude;

    @Column(name ="longitude")
    private String longitude;

    @Column(name ="main_num")
    private String mainNum;

    @Column(name ="main_fax")
    private String mainFax;

    @Column(name ="phone")
    private String phone;

    @Column(name = "operation")
    private String operation;

    @Column(name = "charge_unit_price")
    private Integer chargeUnitPrice;

    public interface MapMarker {
        int getId();
        String getLatitude();
        String getLongitude();
        String getNameKr();
    }

}

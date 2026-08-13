package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;


@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "company")
public class Company {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name ="id")
    private int id;

    @Column(name ="name_kr")
    @NotBlank(message = "Name is required.")
    private String nameKr;

    @Column(name ="name_en")
    private String nameEn;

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

    @Column(name="zip_code")
    private String zipCode;

    @Column(name="ceo_name")
    private String ceoName;

    @Column(name="phone")
    private String phone;

    @Column(name = "business_number")
    private String businessNumber;

    @Column(name = "operation")
    private String operation;

    public interface CompanyID {
        int getId();
    }
}

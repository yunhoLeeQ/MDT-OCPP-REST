package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name="charger")
public class Charger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name ="id")
    private int id;

    @Column(name ="stationcode")
    private String stationCode;

    @Column(name ="chargetype")
    private int chargeType;

    @Column(name ="madeby")
    private int madeBy;

    @Column(name ="chargerid")
    private int chargerId;

    @Column(name ="outletid")
    private int outletId;

    @Column(name = "delimiter")
    private Integer delimiter;

    @Column(name ="unit_price_uid")
    private Integer unitPriceUID;

    @Column(name ="charger_sn")
    private String chargerSn;

    @Column(name ="paydevice_sn")
    private String payDeviceSN;

    @Column(name ="usim_sn")
    private String usimSN;

    @Column(name ="router_sn")
    private String routerSN;

    @Column(name ="lte_num")
    private String lteNum;

    @Column(name = "cert_key")
    private String certKey;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "charger_model")
    private String chargerModel;

    @Column(name = "charger_capacity")
    private Integer chargerCapacity;

    @Column(name = "software_version")
    private String softwareVersion;

    @Column(name = "firmware_version")
    private String firmware_version;

}

package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "h_certify")
public class HCertify {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name ="id")
    private int id;

    @Column(name="stationcode")
    private String stationCode;

    @Column(name ="chargerid")
    private int chargerId;

    @Column(name ="chargertype")
    private int chargerType;

    @Column(name ="outletid")
    private int outletId;

    @Column(name ="certnum")
    private String certNum;

    @Column(name ="password")
    private String password;

    @Column(name ="cert_type")
    private int certType;

    @Column(name ="cert_divier")
    private int certDivier;

    @Column(name ="cert_result")
    private int certResult;

    @Column(name ="cert_operator_by")
    private int certOperatorBy;

    @Column(name ="return_certkey")
    private String returnCertKey;

    @Column(name ="roaming_return")
    private int roamingReturn;

    @Column(name ="roaming_data")
    private String roamingData;

    @Column(name ="received_at")
    private ZonedDateTime receivedAt;

    public interface CertifyListData {
        String getCnameKr();
        String getSnameKr();
        String getChargerId();
        String getOutletId();
        String getReceivedAt();
        String getChargerType();
        String getCertNum();
        String getCertOperatorBy();
        String getCertType();

        Integer getCompanyId();
        String getStationId();
    }
}

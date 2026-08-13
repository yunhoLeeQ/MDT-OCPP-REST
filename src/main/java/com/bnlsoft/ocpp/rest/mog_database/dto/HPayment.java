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
@Table(name = "h_payment")
public class HPayment {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name ="id")
    private int id;

    @Column(name="stationcode")
    private String stationCode;

    @Column(name ="chargerid")
    private int chargerId;

    @Column(name ="outletid")
    private int outletId;

    @Column(name ="delimiter")
    private int delimiter;

    @Column(name ="charging_cost")
    private int chargingCost;

    @Column(name ="charging_wattage")
    private double chargingWattage;

    @Column(name ="transaction_date")
    private ZonedDateTime transactionDate;

    @Column(name ="origin_transaction_date")
    private ZonedDateTime originTransactionDate;

    @Column(name ="approval_num")
    private String approvalNum;

    @Column(name ="approval_unique_num")
    private String approvalUniqueNum;

    @Column(name ="payment_response_code")
    private int paymentResponseCode;

    @Column(name ="card_response_message")
    private String cardResponseMessage;

    @Column(name ="card_response_code")
    private String cardResponseCode;

    @Column(name ="certify_key")
    private String certifyKey;

    @Column(name ="received_at")
    private ZonedDateTime receivedAt;

    @Column(name ="chargertype")
    private int chargerType;

    public interface DashboardData {
        Integer getTotalPay();
        int getTotalPayCount();
    }

    public interface PaymentListData {
        int getChargerId();

        int getOutletId();

        String getChargerType();

        String getTransactionDate();

        String getApprovalNum();

        int getChargingCost();

        int getPaymentResponseCode();

        String getCardResponseCode();

        String getDelimiter();

        String getCnameKr();

        String getSnameKr();

        Integer getCompanyId();

        String getStationId();
    }
}



























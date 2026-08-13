package com.bnlsoft.ocpp.rest.mog_database.dto;


import java.time.ZonedDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import lombok.Data;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "h_charge_complete")
public class HChargeComplete {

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

    @Column(name ="charge_discharge_amount")
    private float chargeDiscargeAmount;

    @Column(name ="charge_discharge_fare")
    private double chargeDischargeFare;

    @Column(name ="charge_time")
    private int chargeTime;

    @Column(name ="charge_finish_type")
    private int chargeFinishType;

    @Column(name ="charge_start_time")
    private ZonedDateTime chargeStartTime;

    @Column(name ="charge_end_time")
    private ZonedDateTime chargeEndTime;

    @Column(name ="discount_rate")
    private float discountRate;

    @Column(name ="reduced_charge_fare")
    private int reducedChargeFare;

    @Column(name ="apply_unit_price_type")
    private int applyUnitPriceType;

    @Column(name ="certify_key")
    private String certifyKey;

    @Column(name ="started_at_unit_price")
    private float startedAtUnitPrice;

    @Column(name ="end_at_unit_price")
    private float endAtUnitPrice;

    @Column(name ="reserved")
    private String reserved;

    @Column(name ="restapi_request_return")
    private int restapiRequestReturn;

    @Column(name ="restapi_response_data")
    private String restapiResponseData;

    @Column(name ="is_send_me")
    private Integer isSendMe;

    @Column(name ="created_at")
    private ZonedDateTime createdAt;

    @Column(name ="updated_at")
    private ZonedDateTime updatedAt;

    @Column(name ="card_number")
    private String cardNumber;

    @Column(name ="transaction_id")
    private Integer transactionId;

    @Column(name ="error_code")
    private Integer errorCode;

    @Transient
    private String carNumber;
    public interface UseListData {
        String getStationId();
        String getEmSId();
        String getChargerId();
        String getCardNumber();

        String getCarNumber();
        String getCardBy();
        String getUserCertifyDatetime();
        String getChargeDemendType();
        String getChargeDemendAmount();
        String getChargePaymentMethod();
        String getChargeStartDatetime();
        String getChargeEndDatetime();
        String getChargeTime();
        String getApplyUnitPriceName();
        String getUnitpriceDivideName();
        String getChargeStartApplyUnitPrice();
        String getChargeEndApplyUnitPrice();
        String getChargekwh();
        String getChargeAmount();
        String getDiscountPercent();
        String getDiscountAmount();
        String getFinalAmount();
        String getMeAddUnitPrice();
        String getAfterMeAddUnit();
        String getFinalresult();
        String getChargecompleteReason();
        String getChargecompleteCertkey();
        Integer getCompanyId();
        String getSnameKr();
        String getCnameKr();
        String getOutletId();

        String getChargerModel();
        String getErrorCode();
    }
}
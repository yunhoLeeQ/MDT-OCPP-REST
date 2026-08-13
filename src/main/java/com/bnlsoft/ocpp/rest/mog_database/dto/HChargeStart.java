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
@Table(name = "h_charge_start")
public class HChargeStart {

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

    @Column(name ="ask_type")
    private int askType;

    @Column(name ="ask_amount")
    private float askAmount;

    @Column(name ="payment_method")
    private int paymentMethod;

    @Column(name ="battery_status")
    private int batteryStatus;

    @Column(name ="vehicle_soc")
    private float vehicleSoc;

    @Column(name ="total_battery_capacity")
    private int totalBatteryCapacity;

    @Column(name ="current_battery_capacity")
    private int currentBatteryCapacity;

    @Column(name ="current_battery_voltage")
    private int currentBatteryVoltage;

    @Column(name ="bms_sw_version")
    private String bmsSwVersion;

    @Column(name ="possible_amount")
    private float possibleAmount;

    @Column(name ="apply_unit_price_type")
    private int applyUnitPriceType;

    @Column(name ="selected_amount")
    private int selectedAmount;

    @Column(name ="charge_port_type")
    private int chargePointType;

    @Column(name ="certify_key")
    private String certifyKey;

    @Column(name ="reserved")
    private String reserved;

    @Column(name ="created_at")
    private ZonedDateTime createdAt;

    @Column(name ="updated_at")
    private ZonedDateTime updatedAt;
}
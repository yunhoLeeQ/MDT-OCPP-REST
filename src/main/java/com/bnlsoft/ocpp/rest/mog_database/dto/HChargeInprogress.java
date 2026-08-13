package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.Data;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.time.ZonedDateTime;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "h_charge_inprogress")
public class HChargeInprogress {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "battery_charge_electric")
    private float batteryChargeElectric;

    @Column(name = "battery_charge_voltage")
    private float batteryChargeVoltage;

    @Column(name = "battery_status")
    private int batteryStatus;

    @Column(name = "battery_temperature")
    private float batteryTemperature;

    @Column(name = "certify_key")
    private String certifyKey;

    @Column(name = "charge_remain_time")
    private int chargeRemainTime;

    @Column(name = "chargerid")
    private int chargerId;

    @Column(name = "chargertype")
    private int chargerType;

    @Column(name = "created_at")
    private ZonedDateTime createdAt;

    @Column(name = "current_battery_capacity")
    private double currentBatteryCapacity;

    @Column(name = "current_charge_discharge_amount")
    private float currentChargeDischargeAmount;

    @Column(name = "current_charge_discharge_cost")
    private int currentChargeDischargeCost;

    @Column(name = "current_charge_discharge_unitprice")
    private float currentChargeDischargeUnitPrice;

    @Column(name = "outletid")
    private int outletId;

    @Column(name = "reserved")
    private String reserved;

    @Column(name = "stationcode")
    private String stationCode;

    @Column(name = "total_battery_capacity")
    private int totalBatteryCapacity;

    @Column(name = "updated_at")
    private ZonedDateTime updatedAt;

    @Column(name = "vehicle_soc")
    private float vehicleSoc;
}

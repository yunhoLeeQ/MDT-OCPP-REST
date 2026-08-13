package com.bnlsoft.ocpp.rest.mog_database.dto;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatus;
import com.ocpp.std.v16.req.StatusNotificationRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Optional;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name = "h_charger_info")
public class HChargerInfo {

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

    @Column(name ="ins")
    private String ins;

    @Column(name ="created_at")
    private ZonedDateTime createdAt;

    @Column(name ="updated_at")
    private ZonedDateTime updatedAt;

    @Column(name ="chargermode")
    private String chargerMode;

    @Column(name ="chargerstatus")
    private String chargerStatus;

    @Column(name ="chargerwattage")
    private float chargerWattage;

    public interface StatusListData {
        Integer getChargerNo();
        String getStationCode();
        Integer getChargerId();
        Integer getOutletId();
        Integer getChargerType();
        String getChargerTypeStr();
        String getChargerModel();
        String getMadeBy();
        String getMadeByStr();
        String getChargerSn();
        String getCertKey();
        String getSaveName();
        String getInsStr();
        String getIns();

        Integer getCompanyId();

        String getNameKr();
    }

    public interface DashboardData {
        int getReadyStatus();
        int getChargingStatus();
    }
}

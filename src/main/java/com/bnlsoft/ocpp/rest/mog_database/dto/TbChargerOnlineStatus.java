package com.bnlsoft.ocpp.rest.mog_database.dto;

import com.bnlsoft.ocpp.rest.mog_database.dto.domain.OnlineStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_charger_online_status")
public class TbChargerOnlineStatus {

    @Id
    /** 고유 식별자 */
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COS_IDX")
    private Long cosIdx;

    /** 회사 ID */
    @Column(name = "CORP_ID", nullable = false)
    private String corpId; // 회사 ID

    /** 충전소 ID */
    @Column(name = "RECHGST_ID", nullable = false)
    private String rechgstId; // 충전소 ID

    /** 충전기 ID */
    @Column(name = "RECHGR_ID", nullable = false)
    private String rechgrId; // 충전기 ID

    /** 마지막 OCPP 수신 전문 */
    @Column(name = "LAST_ACTION")
    private String lastAction;

    /** 마지막 OCPP 수신 시간 */
    @Column(name = "LAST_RECEIVED_AT")
    private LocalDateTime lastReceivedAt;

    /** 충전기 온라인 상태 */
    @Enumerated(EnumType.STRING)
    @Column(name = "IS_ONLINE")
    private OnlineStatus isOnline;

    /** 생성 일시 */
    @Column(name = "CREATED_AT", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 수정 일시 */
    @Column(name = "UPDATED_AT", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

}

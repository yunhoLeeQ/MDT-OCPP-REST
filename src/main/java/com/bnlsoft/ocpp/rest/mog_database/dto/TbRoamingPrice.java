package com.bnlsoft.ocpp.rest.mog_database.dto;

import java.io.Serializable;
import java.time.ZonedDateTime;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@DynamicInsert
@DynamicUpdate
@Table(name="tb_member_roaming_price")
public class TbRoamingPrice {
    @EmbeddedId
    private TbRoamingPrice.Key key;

    @Column(name = "BUSINESS_NAME")
    private String businessName;

    @Column(name = "START_WATT")
    private Integer startWatt;

    @Column(name = "END_WATT")
    private Integer endWatt;

    @Column(name = "ROAMING_PRICE")
    private Double roamingPrice;

    @Column(name = "CALCULATE_PRICE")
    private Double calculatePrice;

    @Column(name = "MEMBERSHIP_ROAMING_PRICE")
    private Double membershipRoamingPrice;

    @Column(name = "MEMBERSHIP_CALCULATE_PRICE")
    private Double membershipCalculatePrice;

    @Column(name = "CREATED_AT")
    private ZonedDateTime createAt;

    @Column(name = "UPDATED_AT")
    private ZonedDateTime updatedAt;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable {
        /** 로밍 회원사 고유 ID */
        @Column(name = "BUSINESS_ID", nullable = false)
        private String businessId;
        /** 협약 단가 기준 순번 */
        @Column(name = "ROAMING_IDX", nullable = false)
        private Integer roamingIdx;
        /** 단가 정보 그룹내 개별 단가 순번 */
        @Column(name = "PRICE_SUB_IDX", nullable = false)
        private Integer priceSubIdx;
        /** 회사 고유 ID */
        @Column(name = "COMPANY_ID", nullable = false)
        private Integer companyId;
    }
}

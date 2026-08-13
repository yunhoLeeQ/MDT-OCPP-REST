package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbRoamingPrice;

public interface TbRoamingPriceRepository extends JpaRepository<TbRoamingPrice, TbRoamingPrice.Key> {
    @Query(value = "SELECT * FROM tb_member_roaming_price m " +
            "WHERE m.business_id = :businessId " +
            "AND m.company_id = :companyId " +
            "AND m.roaming_idx = :roamingIdx " +
            "AND :watt BETWEEN m.start_watt AND m.end_watt " +
            "LIMIT 1",
            nativeQuery = true)
    Optional<TbRoamingPrice> findFirstByBusinessIdAndCompanyIdAndRomaingIdxAndWatt(
            @Param("businessId") String businessId,
            @Param("companyId") int companyId,
            @Param("roamingIdx") int romingIdx,
            @Param("watt") int watt);
}

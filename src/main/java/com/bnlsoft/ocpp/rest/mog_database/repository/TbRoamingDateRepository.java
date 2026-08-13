package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.time.ZonedDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbRoamingDate;

public interface TbRoamingDateRepository extends JpaRepository<TbRoamingDate, TbRoamingDate.Key> {
    @Query(value = "SELECT * FROM tb_member_roaming_date m " +
            "WHERE m.business_id = :businessId " +
            "AND m.company_id = :companyId " +
            "AND :date BETWEEN m.start_date AND m.end_date " +
            "LIMIT 1",
            nativeQuery = true)
    Optional<TbRoamingDate> findFirstByBusinessIdAndCompanyIdAndDate(
            @Param("businessId") String businessId,
            @Param("companyId") int companyId,
            @Param("date") ZonedDateTime date);
}

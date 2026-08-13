package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsCert;
import com.ocpp.std.v16.type.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CsmsCertRepository extends JpaRepository<CsmsCert, CsmsCert.Key>
{
    Optional<CsmsCert> findByUserTypeCdAndCertCont(UserType userType, String certCont);

    List<CsmsCert> findAllByKey_CorpID(String corpID);

    @Query(nativeQuery = true, value = "SELECT SF_LOCAL_CERT_SEQ(:corpID, :rechgstId, :rechgrId)")
    Integer getCertSeq(@Param(value = "corpID")String corpID, @Param(value ="rechgstId") String rechgstId, @Param(value = "rechgrId") String rechgrId);
}

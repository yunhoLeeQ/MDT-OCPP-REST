package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CsmsBootRepository extends JpaRepository<CsmsBoot, CsmsBoot.Key>
{
	
//    Optional<CsmsBoot> findByCpvendorAndModel(String cpvender, String model);
    Optional<CsmsBoot> findByKey_RechgstIDAndKey_RechgrID(String rechgstID, String rechgrID);
    List<CsmsBoot> findAllByKey_CorpID(String corpID);
}

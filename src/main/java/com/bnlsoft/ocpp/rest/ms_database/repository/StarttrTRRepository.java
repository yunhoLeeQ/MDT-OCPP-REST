package com.bnlsoft.ocpp.rest.ms_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.ms_database.dto.StarttrTR;

public interface StarttrTRRepository extends JpaRepository<StarttrTR, StarttrTR.Key>
{
    Optional<StarttrTR> findFirstByOrderByTranIdDesc();

    Optional<StarttrTR> findFirstByRechgstIDAndRechgrIDAndCnnctrIdOrderByTranIdDesc(String rechgstid, String rechgrid,String cnnctrid);

    Optional<StarttrTR> findFirstByRechgstIDAndRechgrIDOrderByTranIdDesc(String rechgstid, String rechgrid);

    Optional<StarttrTR> findByRechgstIDAndRechgrIDAndTranId(String rechgstid, String rechgrid, Integer tranId);

    Optional<StarttrTR> findByRechgstIDAndRechgrIDAndCnnctrIdAndTranId(String rechgstid, String rechgrid, String cnnctrId, Integer tranId);
}

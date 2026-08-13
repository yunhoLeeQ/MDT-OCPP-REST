package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsUpc;
import com.ocpp.std.v16.type.UserType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

public interface CsmsUpcRepository extends JpaRepository<CsmsUpc, CsmsUpc.Key>
{
    Optional<CsmsUpc> findByKey_RechgstIDAndKey_RechgrID(String rechgstID, String rechgrID);

    Optional<CsmsUpc> findByKeyRechgstIDAndKeyRechgrIDAndKeyUserTypeCd(String rechgstID, String rechgrID, UserType userType);

    Optional<CsmsUpc> findByKeyRechgstIDAndKeyRechgrIDAndKeyUserTypeCdAndHr(String rechgstID, String rechgrID, UserType userType, String hr);

    @Query(value = "select * from v_csms_upc where RECHGST_ID = :rechgstID and RECHGR_ID = :rechgrID and CORP_ID = :corpID", nativeQuery = true)
    List<CsmsUpc> selectUpcList(@Param(value = "rechgstID") String rechgstId, @Param(value = "rechgrID") String rechgrId, @Param(value = "corpID") String corpID);
    
    List<CsmsUpc> findByKeyRechgstIDAndKeyRechgrIDAndKeyCorpID(String rechgstId,String rechgrId, String corpId);

    List<CsmsUpc> findAllByKeyRechgstIDAndKeyRechgrIDAndKeyCorpIDAndHr(String rechgstID, String rechgrID, String corpID,String hr);


}
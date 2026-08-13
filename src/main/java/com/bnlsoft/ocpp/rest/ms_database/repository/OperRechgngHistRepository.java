package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgngHist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OperRechgngHistRepository extends JpaRepository<OperRechgngHist, OperRechgngHist.Key>
{
    Optional<OperRechgngHist> findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDOrderByKey_RegDttmDesc(String coprID, String rechgstID, String rechgrID, String cnnctrID);

    // TODO : 테스트 후 삭제
    //List<OperRechgngHist> findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDAndTrnIdOrderByKey_RegDttmDesc(String coprID, String rechgstID, String rechgrID, String cnnctrID, Integer tranId);

    List<OperRechgngHist> findAllByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDAndTrnIdOrderByKey_RegDttmDesc(String coprID, String rechgstID, String rechgrID, String cnnctrID, Integer tranId);

    default List<OperRechgngHist> findAllForStopTransaction(OperRechgngHist.Key key, Integer tranId)
    {
        return findAllByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDAndTrnIdOrderByKey_RegDttmDesc(key.getCorpID(), key.getRechgstID(), key.getRechgrID(), key.getCnnctrID(), tranId);
    }
}

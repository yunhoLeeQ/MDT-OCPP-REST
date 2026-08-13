package com.bnlsoft.ocpp.rest.ms_database;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsBoot;
import com.bnlsoft.ocpp.rest.ms_database.dto.SpStatusModRegResult;
import org.springframework.stereotype.Service;

import javax.persistence.EntityManager;
import javax.persistence.ParameterMode;
import javax.persistence.PersistenceContext;
import javax.persistence.StoredProcedureQuery;

@Service
public class StatusModRegService
{
    @PersistenceContext
    EntityManager entityManager;

    public SpStatusModRegResult statusModReg(CsmsBoot master, String cnnctrId, String status)
    {
        StoredProcedureQuery spq = entityManager.createNamedStoredProcedureQuery(SpStatusModRegResult.NamedQueryModReg);
        spq.setParameter("_CORP_ID", master.getKey().getCorpID());
        spq.setParameter("_RECHGST_ID", master.getKey().getRechgstID());
        spq.setParameter("_RECHGR_ID", master.getKey().getRechgrID());
        spq.setParameter("_CNNCTR_ID", cnnctrId);
        spq.setParameter("_MODE", status);
        spq.registerStoredProcedureParameter("RESULT", Integer.class, ParameterMode.OUT);
        spq.registerStoredProcedureParameter("MSG", String.class, ParameterMode.OUT);

        spq.execute();

        SpStatusModRegResult result = new SpStatusModRegResult();
        result.setResult((int) spq.getOutputParameterValue("RESULT"));
        result.setMsg((String) spq.getOutputParameterValue("MSG"));
        return result;
    }
}

package com.bnlsoft.ocpp.rest.ms_database.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.NamedStoredProcedureQuery;
import javax.persistence.ParameterMode;
import javax.persistence.StoredProcedureParameter;

@NamedStoredProcedureQuery(
        name = SpStatusModRegResult.NamedQueryModReg,
        procedureName = "SP_STATUS_MODE_REG",
        resultClasses = SpStatusModRegResult.class,
        parameters = {
                @StoredProcedureParameter(name = "_CORP_ID", type = String.class, mode = ParameterMode.IN)
                ,@StoredProcedureParameter(name = "_RECHGST_ID", type = String.class, mode = ParameterMode.IN)
                ,@StoredProcedureParameter(name = "_RECHGR_ID", type = String.class, mode = ParameterMode.IN)
                ,@StoredProcedureParameter(name = "_CNNCTR_ID", type = String.class, mode = ParameterMode.IN)
                ,@StoredProcedureParameter(name = "_MODE", type = String.class, mode = ParameterMode.IN)
        }
)
@Data
@Entity
@NoArgsConstructor
public class SpStatusModRegResult
{
    public static final String NamedQueryModReg = "SP_STATUS_MODE_REG";

    @Id
    private long id;

    private int result;
    private String msg;
}

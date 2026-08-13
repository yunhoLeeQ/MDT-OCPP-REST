package com.bnlsoft.ocpp.rest.ms_database.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class CsmsFirmwareID implements Serializable
{
    /** 법인아이디 */
    @Column(name = "CORP_ID")
    private String corpID;
    /** 충전소아이디 */
    @Column(name = "RECHGST_ID")
    private String rechgstID;
    /** 충전기아이디 */
    @Column(name = "RECHGR_ID")
    private String rechgrID;
    /** 업데이트요청일시 */
    @Column(name = "UPT_REQ_DTTM")
    private String uptReqDttm;
    /** 충전기제조사 */
    @Column(name = "CPVENDOR")
    private String cpvendor;
    /** 모델명 */
    @Column(name = "MODEL")
    private String model;
}

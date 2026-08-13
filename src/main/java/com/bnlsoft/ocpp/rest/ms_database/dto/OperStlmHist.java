package com.bnlsoft.ocpp.rest.ms_database.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Convert;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.Table;

import com.bnlsoft.ocpp.rest.ms_database.ZonedDateTimeConverter;

import java.io.Serializable;
import java.time.ZonedDateTime;

/** 운영결제이력 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "oper_stlm_hist")
public class OperStlmHist
{
    @EmbeddedId
    private Key key;

    /** 충전소아이디 */ @Column( name = "RECHGST_ID") private String rechgstId;
    /** 충전기아이디 */ @Column( name = "RECHGR_ID") private String rechgrId;
    /** 커넥터아이디 */ @Column( name = "CNNCTR_ID") private String cnnctrId;
    /** 충전이력아이디 */ @Column( name = "TRN_ID") private Integer trnId;
    /** 승인식별자 */ @Column( name = "IDTAG") private String IDTAG;
    /** 응답코드 */ @Column( name = "ERR_CODE") private String errCode;
    /** 카드번호 */ @Column( name = "CARD_NO") private String cardNo;
    /** 할부개월 */ @Column( name = "HALBU_MNBY") private Integer halbuMnby;
    /** 승인금액 */ @Column( name = "T_AMT") private Integer tAmt;
    /** 승인일자 */ @Column( name = "TRN_DATE") private String trnDate;
    /** 승인시간 */ @Column( name = "TRN_TIME") private String trnTime;
    /** 승인번호 */ @Column( name = "AUTH_NO") private String authNo;
    /** 가맹점번호 */ @Column( name = "MER_NO") private String merNo;
    /** 가맹점일련번호 */ @Column( name = "TRAN_SERIAL") private String tranSerial;
    /** 발급사명 */ @Column( name = "STL_INST") private String stlInst;
    /** 매입사명 */ @Column( name = "REQ_INST") private String reqInst;

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 결제관리번호(TID) */
        @Column( name = "STLM_MNG_NO")
        private String stlmMngNo;

        /** 결제요청일시 */
        @Column( name = "STLM_REQ_DTTM")
        @Convert( converter = ZonedDateTimeConverter.class )
        private ZonedDateTime stlmReqDttm;

        /** 결제상태(승인취소) */
        @Column( name = "STLM_STATUS")
        private String stlmStatus;

        /** 결재구분 */
        @Column( name = "STLM_DIV")
        private String stlmDiv;
    }
}
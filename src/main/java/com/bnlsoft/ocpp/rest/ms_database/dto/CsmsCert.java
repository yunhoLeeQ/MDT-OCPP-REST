package com.bnlsoft.ocpp.rest.ms_database.dto;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.ocpp.std.v16.type.AuthorizationStatus;
import com.ocpp.std.v16.type.CertType;
import com.ocpp.std.v16.type.IdTagInfo;
import com.ocpp.std.v16.type.UserType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import java.io.Serializable;

/*
create table v_csms_cert
(
    CORP_ID      varchar(20)  not null comment '법인아이디',
    USER_TYPE_CD varchar(20)  null comment '사용자유형[C법인,M회원,N비회원,K비회원(환경부)',
    CERT_TYPE    varchar(20)  not null comment '인증유형(VHRNO차량번호, RFID RFID, CRCD 신용카드 등)',
    CERT_CONT    varchar(100) null comment '인증값',
    USER_NO      varchar(10)  not null comment '사용자번호'
    USER_NM      varchar(??)    null comment '사용자명',
)
    comment '관제서버 인증마스터
Authorize.req
Authorize.conf
(TB_CSMS_RFID) - user_type_cd + cert_cont  = idtag가 된다.
 */
/** 관제서버 인증마스터 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "v_csms_cert")
public class CsmsCert
{
    @EmbeddedId
    private Key key;
    /** 사용자유형 */
    @Column(name = "USER_TYPE_CD")
    @Enumerated(EnumType.STRING)
    private UserType userTypeCd;
    /** 인증값 */
    @Column(name = "CERT_CONT")
    private String certCont;
    /** 사용자명 */
    @Column(name = "USER_NM")
    private String userNm;


    public AuthTR toAuthTR(CsmsBoot master, String msgid, AuthorizationStatus status)
    {
        AuthTR.Key trKey = AuthTR.Key.builder()
                .corpID(master.getKey().getCorpID())
                .rechgstID(master.getKey().getRechgstID())
                .rechgrID(master.getKey().getRechgrID())
                .regDttm(ServerConfig.now())
                .build();

        AuthTR tr = new AuthTR();
        tr.setKey(trKey);
        tr.setUserTypeCd(getUserTypeCd());
        tr.setCertType(getKey().getCertType());
        tr.setExpiredDate(null);
        tr.setUuid(msgid);
        tr.setIdtag(getUserTypeCd().name() + getCertCont());
        tr.setAuthStatus(status);
        tr.setUserNO(getKey().getUserNo());
        return tr;
    }

    @Builder
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Key implements Serializable
    {
        /** 법인아이디 */
        @Column(name = "CORP_ID", nullable = false)
        private String corpID;
        /** 인증유형 */
        @Column(name = "CERT_TYPE", nullable = false)
        @Enumerated(EnumType.STRING)
        private CertType certType;
        /** 사용자번호 */
        @Column(name = "USER_NO", nullable = false)
        private String userNo;
    }

    public Response toResponse(String msgId, AuthorizationStatus status)
    {
        IdTagInfo idTagInfo = new IdTagInfo();
        idTagInfo.setParentIdTag(getUserTypeCd().name() + getCertCont());
        idTagInfo.setStatus(status);
        idTagInfo.setExpiryDate(null);

        return Response.builder()
                .idTagInfo(idTagInfo)
                .msgId(msgId)
                .build();
    }

    @Builder
    @Data
    public static class Response
    {
        private String msgId;
        private IdTagInfo idTagInfo;
    }
}

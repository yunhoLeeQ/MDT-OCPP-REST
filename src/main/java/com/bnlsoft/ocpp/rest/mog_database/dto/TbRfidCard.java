package com.bnlsoft.ocpp.rest.mog_database.dto;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_rfid_card")
public class TbRfidCard {

    @Id
    /** RFID 고유값 */
    @Column(name = "RFID_IDX")
    private Integer rfidIdx;

    /** T머니(환경부)/업체발급  */
    @Column(name = "RFID_TYPE")
    private String rfidType;

    /** 카드번호16자리 */
    @Column(name = "RFID_NUMBER")
    private String rfidNumber;

    /** 회사명 */
    @Column(name = "COMPANY_NAME_KR")
    private String companyNameKr;

    /** 충전소명 */
    @Column(name = "CHARGESTATION_NAME_KR")
    private String chargestationNameKr;

    /** 카드번호등록자 */
    @Column(name = "REG_USERID")
    private String regUserId;

    /** 카드번호정보 등록일시 */
    @Column(name = "REG_DT")
    private String regDt;

    /** 카드번호수정자 */
    @Column(name = "MOD_USERID")
    private String modUserId;

    /** 카드번호 수정일시 */
    @Column(name = "MOD_DT")
    private String modDt;

    /** RFID카드 등록여부 */
    @Column(name = "RFID_YN")
    private String rfidYn;

    /** 충전소.id값 */
    @Column(name = "id")
    private Integer id;
    
    /** 충전소.sid값 */
    @Column(name = "sid")
    private String sid;
}

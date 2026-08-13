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
@Table(name = "tb_car")
public class TbCar {

    @Id
    /** CAR 고유값 */
    @Column(name = "CAR_IDX")
    private Integer carIdx;

    /** 개인/버스 구분  */
    @Column(name = "CAR_TYPE")
    private String carType;

    /** 버스/승용/택시/화물 구분 */
    @Column(name = "CAR_KIND")
    private String carKind;

    /** 차량번호 */
    @Column(name = "CAR_NUMBER")
    private String carNumber;

    /** 차량모델 */
    @Column(name = "CAR_MODEL")
    private String carModel;

    /** 운행하는 노선의 정보 */
    @Column(name = "CAR_ROUTE")
    private String carRoute;

    /** 회사명 */
    @Column(name = "COMPANY_NAME_KR")
    private String companyNameKr;

    /** 충전소명 */
    @Column(name = "CHARGESTATION_NAME_KR")
    private String chargestationNameKr;

    /** 차량번호정보 등록자 */
    @Column(name = "REG_USERID")
    private String regUserId;

    /** 차량번호정보 등록일시 */
    @Column(name = "REG_DT")
    private String regDt;

    /** 차량번호정보 수정자 */
    @Column(name = "MOD_USERID")
    private String modUserId;

    /** 차량번호정보 수정일시 */
    @Column(name = "MOD_DT")
    private String modDt;

    /** RFID 고유값 */
    @Column(name = "RFID_IDX")
    private Integer rfidIdx;

    /** 충전소.id값 */
    @Column(name = "id")
    private Integer id;
    
    /** 충전소.sid값 */
    @Column(name = "sid")
    private String sid;
}

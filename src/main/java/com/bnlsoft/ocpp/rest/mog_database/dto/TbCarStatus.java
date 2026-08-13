package com.bnlsoft.ocpp.rest.mog_database.dto;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/*
create table tb_car_status
(
    car_number
    token_id
    car_status
    chargebox_i
    chargepoint_id
    connector_id
    transaction_id
)
   
 */
@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_car_status")
public class TbCarStatus
{
    
    /** 차량번호 */
    @Column( name = "car_number" )
    private String carNumber;
    
    /** 회원토큰 */
    @Id
    @Column( name = "token_id" )
    private String tokenId;

    /** 차량상태 */
    @Column( name = "car_status" )
    private String carStatus;

    /** 충전소 아이디*/
    @Column( name = "chargebox_id" )
    private String chargeBoxId;
    
    /** 충전기 아이디*/
    @Column( name = "chargepoint_id" )
    private String chargePointId;

    /** 커넥터 아이디*/
    @Column( name = "connector_id" )
    private String connectorId;

    /** 트랜잭션 아이디*/
    @Column( name = "transaction_id" )
    private Integer transactionId;
    
}

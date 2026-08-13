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
@Table(name = "tb_payment_details")
public class TbPaymentDetails
{
    @Id
    /** Id */
    @Column( name = "id" )
    private Integer id;
    
    /** 카드 결제 금액(할인 후) */
    @Column( name = "price" )
    private String price;

    /** 충전 설정 결제 금액 */
    @Column( name = "paymentAmount" )
    private String paymentAmount;

    /** 사용 포인트 */
    @Column( name = "point" )
    private String point;

    /** 할인 금액 */
    @Column( name = "discount" )
    private String discount;
    

    /** 등록일 */
    @Column( name = "created_at" )
    private String createdAt;

    /** 사용자 토큰아이디*/
    @Column( name = "token_id" )
    private String tokenId;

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

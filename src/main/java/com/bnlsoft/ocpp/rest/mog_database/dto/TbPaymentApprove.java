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
@Table(name = "tb_payment_approve")
public class TbPaymentApprove
{
    @Id
    /** 빌키 */
    @Column( name = "billing_key" )
    private String billingKey;
    
    /** 빌링승인날짜 */
    @Column( name = "pay_date" )
    private String payDate;

    /** 빌링승인시간 */
    @Column( name = "pay_time" )
    private String payTime;

    /** 금액 */
    @Column( name = "price" )
    private String price;
    
    /** 거래ID */
    @Column( name = "tid" )
    private String tid;

    /** 승인번호 */
    @Column( name = "appl_num" )
    private String applNum;

    /** 고객 토큰*/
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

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
@Table(name = "tb_payment_cancel_repay")
public class TbPaymentCancelRepay
{
    @Id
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
    
    /** 금액 */
    @Column( name = "price" )
    private String price;
    
    /** 부분취소 금액 */
    @Column( name = "cancel_price" )
    private String cancelPrice;
    
    /** 취소 후 남은 금액 */
    @Column( name = "confirm_price" )
    private String confirmPrice;

    /** 취소요청시간 */
    @Column( name = "timestamp" )
    private String timestamp;

    /** 원거래 ID */
    @Column( name = "tid" )
    private String tid;

    /** 취소거래 ID */
    @Column( name = "c_tid" )
    private String cTid;

    
}

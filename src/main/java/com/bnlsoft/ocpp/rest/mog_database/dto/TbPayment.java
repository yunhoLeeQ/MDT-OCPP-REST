package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_payment")
public class TbPayment {
    @Id
    @Column( name = "billing_key" )
    private String billingKey;

    @Column( name = "card_result_code" )
    private String cardResultCode;

    @Column( name = "card_kind" )
    private String cardKind;

    @Column( name = "pay_date" )
    private String payDate;

    @Column( name = "pay_time" )
    private String payTime;

    @Column( name = "tid" )
    private String tid;

    @Column( name = "token_id" )
    private String tokenId;

    @Column( name = "card_delegate" )
    private String cardDelegate;

    @Column( name = "card_img" )
    private String cardImg;

    @Column( name = "card_number" )
    private String cardNumber;
}

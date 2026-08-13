package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_membership_card")
public class TbMembershipCard {

    @Id
    @Column(name = "ID")
    private String id;

    @Column(name = "COMPANY_ID")
    private String commanyId;

    @Column(name = "CARD_NUMBER")
    private String cardNumber;

    @Column(name = "TOKEN_ID")
    private String tokenId;

    @Column(name = "CARD_STATUS")
    private String cardStatus;

    @Column(name = "CREATED_AT")
    private String createdAt;

    @Column(name = "UPDATED_AT")
    private String updatedAt;

}

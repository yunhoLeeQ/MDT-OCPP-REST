package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.ZonedDateTime;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_payment_status")
public class TbPaymentStatus {
    @Id
    @Column( name = "pu_id" )
    private Integer puId;

    @Column( name = "status" )
    private Integer status;

    @Column( name = "token_id" )
    private String tokenId;

    @Column( name = "chargebox_id" )
    private String chargeBoxId;

    @Column( name = "chargepoint_id" )
    private String chargePointId;

    @Column( name = "connector_id" )
    private String connectorId;

    @Column( name = "transaction_id" )
    private Integer transactionId;

    @Column( name = "created_at" )
    private ZonedDateTime createdAt;

    @Column( name = "updated_at" )
    private ZonedDateTime updatedAt;
}

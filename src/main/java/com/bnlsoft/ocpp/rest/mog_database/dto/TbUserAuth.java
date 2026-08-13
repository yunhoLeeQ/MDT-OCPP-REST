package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.apachecommons.CommonsLog;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_user_auth")
public class TbUserAuth {
    @Id
    @Column(name = "user_card_no")
    private String userCardNo;

    @Column(name = "business_id")
    private String businessId;

    @Column(name = "card_stop_status")
    private String cardStopStatus;
}

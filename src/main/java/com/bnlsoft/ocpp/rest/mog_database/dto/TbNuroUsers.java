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
@Table(name = "tb_nuro_users")
public class TbNuroUsers {

    @Id
    @Column(name = "token_id")
    private String tokenId;
}

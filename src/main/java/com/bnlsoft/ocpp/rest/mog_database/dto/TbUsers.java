package com.bnlsoft.ocpp.rest.mog_database.dto;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "tb_users")
public class TbUsers {

    @Id
    @Column(name = "token_id")
    private String tokenId;

    @Column(name = "user_no")
    private Integer userNo;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "phone")
    private String phone;

    @Column(name = "name")
    private String name;

    @Column(name = "address")
    private String address;

    @Column(name = "sns_check")
    private String snsCheck;

    @Column(name = "is_enabled")
    private String isEnabled;

    @Column(name = "marketingAlarm")
    private String marketingAlarm;

    @Column(name = "naviApp")
    private String naviApp;

    @Column(name = "nickname")
    private String nickname;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "AUTO_PAY_SET")
    private String autoPaySet;

    @Column(name = "PAY_AMOUNT_SET")
    private String payAmountSet;
}

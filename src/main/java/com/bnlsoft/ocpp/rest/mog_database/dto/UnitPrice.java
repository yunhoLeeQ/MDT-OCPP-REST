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
@Table(name = "unit_price")
public class UnitPrice {

    @Id
    @Column(name = "id")
    Integer id;

    @Column(name = "created_at")
    String createdAt;

    @Column(name = "default_increment_unit_percent")
    Double defaultIncrementUnitPercent;

    @Column(name = "description")
    String description;

    @Column(name = "last_name")
    String lastName;

    @Column(name = "name")
    String name;
}

package com.bnlsoft.ocpp.rest.mog_database.dto;

import javax.persistence.*;

import lombok.*;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Table(name = "unit_price_detail")
public class UnitPriceDetail {

    @EmbeddedId
    private UnitPriceDetailId id;


    @Column(name = "date")
    String date;

    @Column(name = "price")
    double price;

}

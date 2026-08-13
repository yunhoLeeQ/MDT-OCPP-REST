// UnitPriceDetailId.java
package com.bnlsoft.ocpp.rest.mog_database.dto;

import java.io.Serializable;
import lombok.*;

import javax.persistence.Column;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode // 모든 필드를 정확하게 비교하도록 보장
public class UnitPriceDetailId implements Serializable {

    @Column(name = "uid")
    private int uid;

    @Column(name = "divide")
    private int divide;

    @Column(name = "hour")
    private int hour;
}
package com.netcar.entity;

import lombok.Data;

import java.math.BigDecimal;

/** 车型等级与计价规则 */
@Data
public class CarType {
    private Integer id;
    private String name;
    private String icon;
    private BigDecimal basePrice;
    private BigDecimal baseKm;
    private BigDecimal pricePerKm;
    private BigDecimal pricePerMin;
    private BigDecimal nightRate;
    private String description;
    private Integer sort;
    private Integer status;
}

package com.netcar.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 下单请求参数：由 spring-boot-starter-validation 做声明式校验
 */
@Data
public class CreateOrderDTO {

    @NotNull(message = "车型不能为空")
    private Integer carTypeId;

    @NotBlank(message = "起点地址不能为空")
    private String startAddr;

    @NotNull(message = "起点经度不能为空")
    @DecimalMin(value = "73.0", message = "经度超出有效范围")
    @DecimalMax(value = "135.0", message = "经度超出有效范围")
    private BigDecimal startLng;

    @NotNull(message = "起点纬度不能为空")
    @DecimalMin(value = "3.0", message = "纬度超出有效范围")
    @DecimalMax(value = "54.0", message = "纬度超出有效范围")
    private BigDecimal startLat;

    @NotBlank(message = "终点地址不能为空")
    private String endAddr;

    @NotNull(message = "终点经度不能为空")
    @DecimalMin(value = "73.0", message = "经度超出有效范围")
    @DecimalMax(value = "135.0", message = "经度超出有效范围")
    private BigDecimal endLng;

    @NotNull(message = "终点纬度不能为空")
    @DecimalMin(value = "3.0", message = "纬度超出有效范围")
    @DecimalMax(value = "54.0", message = "纬度超出有效范围")
    private BigDecimal endLat;
}

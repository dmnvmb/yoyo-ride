package com.netcar.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 订单 */
@Data
public class Order {
    private Integer id;
    private String orderNo;
    private Integer passengerId;
    private Integer driverId;
    private Integer carTypeId;
    private String startAddr;
    private BigDecimal startLng;
    private BigDecimal startLat;
    private String endAddr;
    private BigDecimal endLng;
    private BigDecimal endLat;
    private BigDecimal distance;
    private Integer duration;
    private BigDecimal estimatedPrice;
    private BigDecimal actualPrice;
    private Integer status;
    private Integer payStatus;
    private Integer evalStatus;
    private String cancelReason;
    private Date createTime;
    private Date acceptTime;
    private Date startTime;
    private Date finishTime;
    private Date cancelTime;

    /* ---- 关联查询字段 ---- */
    private String passengerName;
    private String passengerPhone;
    private String driverName;
    private String driverPhone;
    private String driverRating;
    private String carTypeName;
    private String plateNo;
    private String brand;
    private String color;
}

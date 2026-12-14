package com.netcar.entity;

import lombok.Data;

import java.util.Date;

/** 订单评价 */
@Data
public class Evaluation {
    private Integer id;
    private Integer orderId;
    private Integer passengerId;
    private Integer driverId;
    private Integer score;
    private String tag;
    private String content;
    private Date createTime;

    /* ---- 关联查询字段 ---- */
    private String orderNo;
    private String passengerName;
    private String driverName;
    private Date orderTime;
}

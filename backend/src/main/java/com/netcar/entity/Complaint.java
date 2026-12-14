package com.netcar.entity;

import lombok.Data;

import java.util.Date;

/** 投诉建议 */
@Data
public class Complaint {
    private Integer id;
    private Integer orderId;
    private Integer passengerId;
    private Integer driverId;
    private String type;
    private String content;
    private Integer status;
    private String reply;
    private Date replyTime;
    private Date createTime;

    /* ---- 关联查询字段 ---- */
    private String passengerName;
    private String driverName;
    private String orderNo;
}

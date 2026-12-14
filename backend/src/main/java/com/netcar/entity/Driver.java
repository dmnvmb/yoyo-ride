package com.netcar.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 司机 */
@Data
public class Driver {
    private Integer id;
    private String phone;
    private String password;
    private String realName;
    private Integer gender;
    private String idCard;
    private String licenseNo;
    private String avatar;
    private BigDecimal balance;
    private BigDecimal rating;
    private Integer totalOrders;
    private Integer online;
    private Integer status;
    private String auditRemark;
    private Date createTime;

    /* ---- 关联查询字段 ---- */
    private String plateNo;
    private String carTypeName;
    private Integer carTypeId;
}

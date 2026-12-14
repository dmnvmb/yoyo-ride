package com.netcar.entity;

import lombok.Data;

import java.util.Date;

/** 车辆 */
@Data
public class Vehicle {
    private Integer id;
    private Integer driverId;
    private String plateNo;
    private String brand;
    private String model;
    private String color;
    private Integer carTypeId;
    private Integer seatNum;
    private Integer status;
    private Date createTime;

    /* ---- 关联查询字段 ---- */
    private String driverName;
    private String carTypeName;
}

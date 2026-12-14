package com.netcar.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 乘客 */
@Data
public class Passenger {
    private Integer id;
    private String phone;
    private String password;
    private String nickname;
    private String realName;
    private Integer gender;
    private String avatar;
    private BigDecimal balance;
    private Integer status;
    private Date createTime;
}

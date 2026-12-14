package com.netcar.entity;

import lombok.Data;

import java.util.Date;

/** 管理员 */
@Data
public class Admin {
    private Integer id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String role;
    private Date createTime;
}

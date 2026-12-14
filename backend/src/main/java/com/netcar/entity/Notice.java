package com.netcar.entity;

import lombok.Data;

import java.util.Date;

/** 平台公告 */
@Data
public class Notice {
    private Integer id;
    private String title;
    private String content;
    private String publisher;
    private Integer status;
    private Date createTime;
}

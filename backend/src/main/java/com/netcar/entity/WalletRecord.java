package com.netcar.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/** 钱包流水 */
@Data
public class WalletRecord {
    private Integer id;
    private String userType;
    private Integer userId;
    private Integer type;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private String orderNo;
    private String remark;
    private Date createTime;
}

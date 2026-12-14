package com.netcar.common;

import lombok.Data;

import java.util.List;

/**
 * 分页结果封装
 */
@Data
public class PageResult<T> {

    private long total;
    private List<T> rows;
    private int page;
    private int size;

    public PageResult(long total, List<T> rows, int page, int size) {
        this.total = total;
        this.rows = rows;
        this.page = page;
        this.size = size;
    }
}

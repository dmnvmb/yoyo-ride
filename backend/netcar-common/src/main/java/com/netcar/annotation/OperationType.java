package com.netcar.annotation;

/**
 * 数据库操作类型，供 {@link AutoFill} 标注使用
 */
public enum OperationType {
    /** 插入：填充创建时间与创建人 */
    INSERT,
    /** 更新：填充更新时间与更新人 */
    UPDATE
}

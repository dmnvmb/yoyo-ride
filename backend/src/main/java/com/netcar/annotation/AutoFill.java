package com.netcar.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 公共字段自动填充注解
 *
 * <p>标注在 Mapper 的写入方法上，由 {@code AutoFillAspect} 在方法执行前，
 * 通过反射把 createTime / updateTime 写入第一个实体参数，
 * 避免在每个业务方法里重复赋值。</p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoFill {
    OperationType value();
}

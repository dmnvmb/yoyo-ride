package com.netcar.aspect;

import com.netcar.annotation.AutoFill;
import com.netcar.annotation.OperationType;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Date;

/**
 * 公共字段自动填充切面
 *
 * <p>切点：com.netcar.mapper 包下、带 @AutoFill 注解的方法。
 * 插入操作反射调用 setCreateTime，更新操作反射调用 setUpdateTime；
 * 实体没有对应 setter 时静默跳过，因此可安全用于所有实体。</p>
 */
@Aspect
@Component
public class AutoFillAspect {

    private static final Logger log = LoggerFactory.getLogger(AutoFillAspect.class);

    @Pointcut("execution(* com.netcar.mapper.*.*(..)) && @annotation(com.netcar.annotation.AutoFill)")
    public void autoFillPointCut() {
    }

    @Before("autoFillPointCut()")
    public void autoFill(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);
        if (autoFill == null) {
            return;
        }
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0 || args[0] == null) {
            return;
        }
        Object entity = args[0];
        Date now = new Date();
        if (autoFill.value() == OperationType.INSERT) {
            invokeSetter(entity, "setCreateTime", now);
        } else {
            invokeSetter(entity, "setUpdateTime", now);
        }
    }

    private void invokeSetter(Object entity, String methodName, Date value) {
        try {
            Method setter = entity.getClass().getMethod(methodName, Date.class);
            setter.invoke(entity, value);
        } catch (NoSuchMethodException e) {
            // 实体没有该公共字段，属于正常情况
        } catch (Exception e) {
            log.warn("公共字段自动填充失败: {}", methodName, e);
        }
    }
}

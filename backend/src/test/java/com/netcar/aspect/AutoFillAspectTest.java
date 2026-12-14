package com.netcar.aspect;

import com.netcar.annotation.AutoFill;
import com.netcar.annotation.OperationType;
import com.netcar.entity.CarType;
import com.netcar.entity.Order;
import com.netcar.mapper.OrderMapper;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** AOP 公共字段自动填充切面单元测试 */
class AutoFillAspectTest {

    private final AutoFillAspect aspect = new AutoFillAspect();

    private interface FakeUpdateMapper {
        @AutoFill(OperationType.UPDATE)
        void update(Object entity);
    }

    private JoinPoint joinPoint(Method method, Object entity) {
        JoinPoint jp = mock(JoinPoint.class);
        MethodSignature sig = mock(MethodSignature.class);
        when(jp.getSignature()).thenReturn(sig);
        when(sig.getMethod()).thenReturn(method);
        when(jp.getArgs()).thenReturn(new Object[]{entity});
        return jp;
    }

    @Test
    void insertFillsCreateTime() throws Exception {
        Order order = new Order();
        Method m = OrderMapper.class.getMethod("insert", Order.class);
        aspect.autoFill(joinPoint(m, order));
        assertNotNull(order.getCreateTime());
    }

    @Test
    void updateBranchDoesNotThrowWhenEntityHasNoSetter() throws Exception {
        CarType carType = new CarType();
        Method m = FakeUpdateMapper.class.getMethod("update", Object.class);
        assertDoesNotThrow(() -> aspect.autoFill(joinPoint(m, carType)));
    }

    @Test
    void methodWithoutAnnotationIsIgnored() throws Exception {
        Order order = new Order();
        Method m = OrderMapper.class.getMethod("findById", Integer.class);
        aspect.autoFill(joinPoint(m, order));
        assertNull(order.getCreateTime());
    }
}

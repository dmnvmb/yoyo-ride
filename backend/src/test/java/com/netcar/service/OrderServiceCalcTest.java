package com.netcar.service;

import com.netcar.entity.CarType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

/** 计价、里程与时长算法的纯单元测试（不启动 Spring 容器） */
class OrderServiceCalcTest {

    private final OrderService service = new OrderService();

    private CarType type() {
        CarType t = new CarType();
        t.setBasePrice(new BigDecimal("10.00"));
        t.setBaseKm(new BigDecimal("3"));
        t.setPricePerKm(new BigDecimal("2.5"));
        t.setPricePerMin(new BigDecimal("0.5"));
        t.setNightRate(new BigDecimal("1.2"));
        return t;
    }

    private Date at(int hour, int minute) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, minute);
        return c.getTime();
    }

    @Test
    void dayPriceUsesBasePlusExtraKmPlusDuration() {
        BigDecimal price = service.calcPrice(type(), new BigDecimal("5"), 20, at(14, 0));
        assertEquals(new BigDecimal("25.00"), price);
    }

    @Test
    void nightPriceAppliesNightRate() {
        BigDecimal price = service.calcPrice(type(), new BigDecimal("5"), 20, at(23, 30));
        assertEquals(new BigDecimal("30.00"), price);
    }

    @Test
    void shortTripHasNoExtraKmFee() {
        BigDecimal price = service.calcPrice(type(), new BigDecimal("2"), 10, at(10, 0));
        assertEquals(new BigDecimal("15.00"), price);
    }

    @Test
    void durationAddsThreeMinutesBoarding() {
        assertEquals(63, service.estimateDuration(new BigDecimal("25")));
    }

    @Test
    void distanceOfSamePointIsZeroAndDifferentPointsPositive() {
        assertEquals(new BigDecimal("0.00"), service.estimateDistance(113.3, 23.1, 113.3, 23.1));
        assertTrue(service.estimateDistance(113.298, 23.379, 113.322, 23.135)
                .compareTo(BigDecimal.ZERO) > 0);
    }
}

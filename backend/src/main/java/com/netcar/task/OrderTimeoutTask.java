package com.netcar.task;

import com.netcar.entity.Order;
import com.netcar.mapper.OrderMapper;
import com.netcar.websocket.NotifyWebSocketHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Spring Task 定时任务：超时未接单订单自动取消
 *
 * <p>每 {@code netcar.task.fixed-delay} 毫秒扫描一次待接单（status=0）且创建时间超过
 * {@code netcar.task.timeout-minutes} 分钟的订单，用带状态条件的 UPDATE 保证幂等，
 * 取消成功后通过 WebSocket 通知乘客，避免用户一直停留在"等待接单"状态。</p>
 */
@Component
public class OrderTimeoutTask {

    private static final Logger log = LoggerFactory.getLogger(OrderTimeoutTask.class);

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private NotifyWebSocketHandler notifier;

    @Value("${netcar.task.timeout-minutes:15}")
    private int timeoutMinutes;

    @Scheduled(fixedDelayString = "${netcar.task.fixed-delay:60000}", initialDelay = 10000)
    @Transactional
    public int cancelTimeoutOrders() {
        List<Order> expired = orderMapper.listTimeoutWaiting(timeoutMinutes);
        int canceled = 0;
        for (Order order : expired) {
            // where status = 0 保证并发下只有一个执行者能取消成功
            if (orderMapper.cancel(order.getId(), "超时未接单，系统自动取消") > 0) {
                canceled++;
                notifier.push("passenger", order.getPassengerId(), "ORDER_TIMEOUT",
                        "订单 " + order.getOrderNo() + " 超时未接单，已自动取消");
            }
        }
        if (canceled > 0) {
            log.info("订单超时定时任务：扫描 {} 条，自动取消 {} 条", expired.size(), canceled);
        }
        return canceled;
    }
}

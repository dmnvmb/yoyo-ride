package com.netcar.service;

import com.netcar.common.BizException;
import com.netcar.entity.*;
import com.netcar.mapper.*;
import com.netcar.util.DistributedLock;
import com.netcar.websocket.NotifyWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 订单业务服务：计价、下单、接单、行程流转、支付、评价
 */
@Service
public class OrderService {

    /** 平台抽成比例：司机实得 80% */
    private static final BigDecimal DRIVER_RATE = new BigDecimal("0.8");

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private CarTypeMapper carTypeMapper;
    @Autowired
    private PassengerMapper passengerMapper;
    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private VehicleMapper vehicleMapper;
    @Autowired
    private EvaluationMapper evaluationMapper;
    @Autowired
    private WalletMapper walletMapper;
    @Autowired
    private NotifyWebSocketHandler notifier;
    @Autowired
    private DistributedLock distributedLock;

    /** 根据经纬度估算里程（公里），乘以 1.35 的道路折损系数 */
    public BigDecimal estimateDistance(double sLng, double sLat, double eLng, double eLat) {
        double radLat1 = Math.toRadians(sLat);
        double radLat2 = Math.toRadians(eLat);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(sLng) - Math.toRadians(eLng);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2)
                + Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
        s = s * 6378.137;
        return BigDecimal.valueOf(s * 1.35).setScale(2, RoundingMode.HALF_UP);
    }

    /** 估算时长（分钟）：按平均时速 25km/h，另加 3 分钟上车等待 */
    public int estimateDuration(BigDecimal distance) {
        return (int) Math.ceil(distance.doubleValue() / 25 * 60) + 3;
    }

    /** 计价：起步价 + 超出起步里程部分 × 里程单价 + 时长 × 时长单价，夜间加价 */
    public BigDecimal calcPrice(CarType type, BigDecimal distance, int duration, Date time) {
        BigDecimal price = type.getBasePrice();
        BigDecimal extraKm = distance.subtract(type.getBaseKm());
        if (extraKm.compareTo(BigDecimal.ZERO) > 0) {
            price = price.add(extraKm.multiply(type.getPricePerKm()));
        }
        price = price.add(BigDecimal.valueOf(duration).multiply(type.getPricePerMin()));
        Calendar c = Calendar.getInstance();
        c.setTime(time);
        int hour = c.get(Calendar.HOUR_OF_DAY);
        if (hour >= 23 || hour < 6) {
            price = price.multiply(type.getNightRate());
        }
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    /** 各车型预估价，用于下单页展示 */
    public List<Map<String, Object>> priceList(double sLng, double sLat, double eLng, double eLat) {
        BigDecimal distance = estimateDistance(sLng, sLat, eLng, eLat);
        int duration = estimateDuration(distance);
        List<Map<String, Object>> list = new ArrayList<>();
        for (CarType type : carTypeMapper.listEnabled()) {
            Map<String, Object> item = new HashMap<>();
            item.put("carTypeId", type.getId());
            item.put("name", type.getName());
            item.put("icon", type.getIcon());
            item.put("description", type.getDescription());
            item.put("basePrice", type.getBasePrice());
            item.put("price", calcPrice(type, distance, duration, new Date()));
            item.put("distance", distance);
            item.put("duration", duration);
            list.add(item);
        }
        return list;
    }

    /**
     * 乘客下单：先用分布式锁挡住同乘客的重复提交，锁内完成计价与落库，
     * 与数据库订单号唯一索引共同保证幂等。
     */
    @Transactional
    public Order create(Integer passengerId, Integer carTypeId, String startAddr, Double sLng, Double sLat,
                        String endAddr, Double eLng, Double eLat) {
        String lockKey = "lock:order:create:" + passengerId;
        String token = distributedLock == null ? null : distributedLock.tryLock(lockKey, 10);
        if (distributedLock == null) {
            return doCreate(passengerId, carTypeId, startAddr, sLng, sLat, endAddr, eLng, eLat);
        }
        if (token == null) {
            throw new BizException("请勿重复提交订单");
        }
        try {
            return doCreate(passengerId, carTypeId, startAddr, sLng, sLat, endAddr, eLng, eLat);
        } finally {
            distributedLock.unlock(lockKey, token);
        }
    }

    private Order doCreate(Integer passengerId, Integer carTypeId, String startAddr, Double sLng, Double sLat,
                           String endAddr, Double eLng, Double eLat) {
        CarType type = carTypeMapper.findById(carTypeId);
        if (type == null) {
            throw new BizException("车型不存在");
        }
        BigDecimal distance = estimateDistance(sLng, sLat, eLng, eLat);
        int duration = estimateDuration(distance);
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setPassengerId(passengerId);
        order.setCarTypeId(carTypeId);
        order.setStartAddr(startAddr);
        order.setStartLng(BigDecimal.valueOf(sLng));
        order.setStartLat(BigDecimal.valueOf(sLat));
        order.setEndAddr(endAddr);
        order.setEndLng(BigDecimal.valueOf(eLng));
        order.setEndLat(BigDecimal.valueOf(eLat));
        order.setDistance(distance);
        order.setDuration(duration);
        order.setEstimatedPrice(calcPrice(type, distance, duration, new Date()));
        order.setStatus(0);
        order.setPayStatus(0);
        order.setEvalStatus(0);
        orderMapper.insert(order);
        notifier.broadcastRole("driver", "NEW_ORDER",
                "新订单待接单：" + order.getStartAddr() + " → " + order.getEndAddr());
        return orderMapper.findDetail(order.getId());
    }

    /** 订单号：NC + 精确到秒的时间戳 + 4 位随机数，避免同日高并发撞唯一索引 */
    private String generateOrderNo() {
        return "NC" + new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + String.format("%04d", (int) (Math.random() * 10000));
    }

    /** 司机接单：订单维度加锁，配合 Mapper 的条件 UPDATE 防止并发抢单 */
    @Transactional
    public void accept(Integer orderId, Integer driverId) {
        String lockKey = "lock:order:accept:" + orderId;
        String token = distributedLock == null ? null : distributedLock.tryLock(lockKey, 8);
        if (token == null) {
            if (distributedLock == null) {
                doAccept(orderId, driverId);
            } else {
                throw new BizException("订单正在被处理，请稍后重试");
            }
            return;
        }
        try {
            doAccept(orderId, driverId);
        } finally {
            distributedLock.unlock(lockKey, token);
        }
    }

    private void doAccept(Integer orderId, Integer driverId) {
        Driver driver = driverMapper.findDetail(driverId);
        if (driver == null || driver.getStatus() != 1) {
            throw new BizException("账号状态异常，无法接单");
        }
        int rows = orderMapper.accept(orderId, driverId);
        if (rows == 0) {
            throw new BizException("手慢了，该订单已被其他司机接走");
        }
        Order accepted = orderMapper.findById(orderId);
        notifier.push("passenger", accepted.getPassengerId(), "ORDER_ACCEPTED",
                "司机已接单，订单 " + accepted.getOrderNo() + " 正在赶来");
    }

    /** 司机到达上车点，开始行程 */
    public void start(Integer orderId, Integer driverId) {
        if (orderMapper.start(orderId, driverId) == 0) {
            throw new BizException("订单状态已变更，无法开始行程");
        }
        Order started = orderMapper.findById(orderId);
        notifier.push("passenger", started.getPassengerId(), "TRIP_STARTED", "行程已开始");
    }

    /** 结束行程：结算车费，余额充足则自动扣款并给司机入账 */
    @Transactional
    public Map<String, Object> finish(Integer orderId, Integer driverId) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        BigDecimal price = order.getEstimatedPrice();
        Passenger passenger = passengerMapper.findById(order.getPassengerId());
        boolean enough = passenger.getBalance().compareTo(price) >= 0;
        int payStatus = enough ? 1 : 0;
        if (orderMapper.finish(orderId, driverId, price, payStatus) == 0) {
            throw new BizException("订单状态已变更，无法结束行程");
        }
        if (enough) {
            passengerMapper.deductBalance(order.getPassengerId(), price);
            settle(order, price);
        }
        driverMapper.increaseOrders(driverId);
        notifier.push("passenger", order.getPassengerId(), "TRIP_FINISHED",
                "行程已结束，车费 " + price + " 元");
        Map<String, Object> res = new HashMap<>();
        res.put("price", price);
        res.put("payStatus", payStatus);
        res.put("message", enough ? "行程已结束，车费已自动扣除" : "行程已结束，乘客余额不足，待支付");
        return res;
    }

    /** 乘客主动支付（余额不足时的补付） */
    @Transactional
    public void pay(Integer orderId, Integer passengerId) {
        Order order = orderMapper.findById(orderId);
        if (order == null || !order.getPassengerId().equals(passengerId)) {
            throw new BizException("订单不存在");
        }
        if (order.getPayStatus() == 1) {
            throw new BizException("该订单已支付，请勿重复支付");
        }
        if (order.getStatus() != 3) {
            throw new BizException("行程尚未结束，暂不能支付");
        }
        BigDecimal price = order.getActualPrice() == null ? order.getEstimatedPrice() : order.getActualPrice();
        if (passengerMapper.deductBalance(passengerId, price) == 0) {
            throw new BizException("余额不足，请先充值");
        }
        orderMapper.markPaid(orderId);
        settle(order, price);
    }

    /** 结算：记录乘客扣款流水，并给司机入账 80%（订单状态与扣款由调用方完成） */
    private void settle(Order order, BigDecimal price) {
        Passenger passenger = passengerMapper.findById(order.getPassengerId());
        walletMapper.insert(buildRecord("P", order.getPassengerId(), 2, price.negate(),
                passenger.getBalance(), order.getOrderNo(), "行程支付"));
        Driver driver = driverMapper.findById(order.getDriverId());
        BigDecimal income = price.multiply(DRIVER_RATE).setScale(2, RoundingMode.HALF_UP);
        driverMapper.addBalance(order.getDriverId(), income);
        walletMapper.insert(buildRecord("D", order.getDriverId(), 3, income,
                driver.getBalance().add(income), order.getOrderNo(), "订单收入（平台抽成20%）"));
    }

    private WalletRecord buildRecord(String userType, Integer userId, int type, BigDecimal amount,
                                     BigDecimal balanceAfter, String orderNo, String remark) {
        WalletRecord r = new WalletRecord();
        r.setUserType(userType);
        r.setUserId(userId);
        r.setType(type);
        r.setAmount(amount);
        r.setBalanceAfter(balanceAfter);
        r.setOrderNo(orderNo);
        r.setRemark(remark);
        return r;
    }

    /** 取消订单 */
    @Transactional
    public void cancel(Integer orderId, Integer userId, String role, String reason) {
        Order order = orderMapper.findById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if ("passenger".equals(role) && !order.getPassengerId().equals(userId)) {
            throw new BizException("无权操作该订单");
        }
        if ("driver".equals(role)
                && (order.getDriverId() == null || !order.getDriverId().equals(userId))) {
            throw new BizException("无权操作该订单");
        }
        if (order.getStatus() == 3) {
            throw new BizException("订单已完成，不能取消");
        }
        if (order.getStatus() == 4) {
            throw new BizException("订单已取消");
        }
        if (order.getStatus() == 2) {
            throw new BizException("行程已开始，不能取消，请联系客服处理");
        }
        if (orderMapper.cancel(orderId, reason == null ? "用户取消" : reason) == 0) {
            throw new BizException("订单状态已变更，取消失败，请刷新后重试");
        }
        if ("passenger".equals(role) && order.getDriverId() != null) {
            notifier.push("driver", order.getDriverId(), "ORDER_CANCELED", "乘客已取消订单 " + order.getOrderNo());
        } else if ("driver".equals(role)) {
            notifier.push("passenger", order.getPassengerId(), "ORDER_CANCELED", "司机已取消订单 " + order.getOrderNo());
        }
    }

    /** 评价 */
    @Transactional
    public void evaluate(Integer orderId, Integer passengerId, Integer score, String tag, String content) {
        Order order = orderMapper.findById(orderId);
        if (order == null || !order.getPassengerId().equals(passengerId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != 3) {
            throw new BizException("行程结束后才能评价");
        }
        if (score == null || score < 1 || score > 5) {
            throw new BizException("评分只能是 1~5 分");
        }
        if (order.getEvalStatus() == 1) {
            throw new BizException("该订单已评价");
        }
        Evaluation e = new Evaluation();
        e.setOrderId(orderId);
        e.setPassengerId(passengerId);
        e.setDriverId(order.getDriverId());
        e.setScore(score);
        e.setTag(tag);
        e.setContent(content);
        evaluationMapper.insert(e);
        orderMapper.markEvaluated(orderId);
        BigDecimal avg = driverMapper.avgScore(order.getDriverId());
        if (avg != null) {
            driverMapper.updateRating(order.getDriverId(), avg.setScale(1, RoundingMode.HALF_UP));
        }
    }
}

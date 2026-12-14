package com.netcar.controller;

import com.netcar.common.BizException;
import com.netcar.common.PageResult;
import com.netcar.common.Result;
import com.netcar.common.Roles;
import com.netcar.common.TokenContext;
import com.netcar.entity.*;
import com.netcar.mapper.*;
import com.netcar.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单相关接口（乘客与司机共用）
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private WalletMapper walletMapper;
    @Autowired
    private ComplaintMapper complaintMapper;
    @Autowired
    private EvaluationMapper evaluationMapper;
    @Autowired
    private PassengerMapper passengerMapper;

    /** 我的订单（按当前角色区分乘客/司机视角） */
    @GetMapping("/mine")
    public Result<PageResult<Order>> mine(@RequestParam(required = false) Integer status,
                                          @RequestParam(defaultValue = "1") int page,
                                          @RequestParam(defaultValue = "10") int size) {
        Integer uid = TokenContext.getUserId();
        String role = TokenContext.getRole();
        int offset = (page - 1) * size;
        if ("driver".equals(role)) {
            return Result.ok(new PageResult<>(orderMapper.countByDriver(uid, status),
                    orderMapper.pageByDriver(uid, status, offset, size), page, size));
        }
        return Result.ok(new PageResult<>(orderMapper.countByPassenger(uid, status),
                orderMapper.pageByPassenger(uid, status, offset, size), page, size));
    }

    /** 订单详情 */
    @GetMapping("/{id}")
    public Result<Order> detail(@PathVariable Integer id) {
        Order order = orderMapper.findDetail(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (!Roles.isAdmin()) {
            Integer uid = TokenContext.getUserId();
            boolean owner = order.getPassengerId() != null && order.getPassengerId().equals(uid)
                    || order.getDriverId() != null && order.getDriverId().equals(uid);
            // 司机可在接单大厅查看尚未被接单的订单
            boolean hall = Roles.isDriver() && order.getStatus() != null && order.getStatus() == 0;
            if (!owner && !hall) {
                throw new BizException(403, "无权查看该订单");
            }
        }
        return Result.ok(order);
    }

    /** 乘客下单 */
    @PostMapping
    public Result<Order> create(@RequestBody Map<String, Object> body) {
        if (!"passenger".equals(TokenContext.getRole())) {
            throw new BizException("仅乘客可以下单");
        }
        Order order = orderService.create(TokenContext.getUserId(),
                Integer.valueOf(body.get("carTypeId").toString()),
                (String) body.get("startAddr"),
                Double.valueOf(body.get("startLng").toString()),
                Double.valueOf(body.get("startLat").toString()),
                (String) body.get("endAddr"),
                Double.valueOf(body.get("endLng").toString()),
                Double.valueOf(body.get("endLat").toString()));
        return Result.ok(order);
    }

    /** 取消订单 */
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Integer id, @RequestBody(required = false) Map<String, String> body) {
        orderService.cancel(id, TokenContext.getUserId(), TokenContext.getRole(),
                body == null ? null : body.get("reason"));
        return Result.ok();
    }

    /** 司机接单 */
    @PostMapping("/{id}/accept")
    public Result<Void> accept(@PathVariable Integer id) {
        Roles.requireDriver();
        orderService.accept(id, TokenContext.getUserId());
        return Result.ok();
    }

    /** 司机开始行程 */
    @PostMapping("/{id}/start")
    public Result<Void> start(@PathVariable Integer id) {
        Roles.requireDriver();
        orderService.start(id, TokenContext.getUserId());
        return Result.ok();
    }

    /** 司机结束行程并结算 */
    @PostMapping("/{id}/finish")
    public Result<Map<String, Object>> finish(@PathVariable Integer id) {
        Roles.requireDriver();
        return Result.ok(orderService.finish(id, TokenContext.getUserId()));
    }

    /** 乘客支付 */
    @PostMapping("/{id}/pay")
    public Result<Void> pay(@PathVariable Integer id) {
        Roles.requirePassenger();
        orderService.pay(id, TokenContext.getUserId());
        return Result.ok();
    }

    /** 乘客评价 */
    @PostMapping("/{id}/evaluate")
    public Result<Void> evaluate(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Roles.requirePassenger();
        orderService.evaluate(id, TokenContext.getUserId(),
                Integer.valueOf(body.get("score").toString()),
                (String) body.get("tag"), (String) body.get("content"));
        return Result.ok();
    }

    /** 司机：接单大厅 */
    @GetMapping("/pending")
    public Result<List<Order>> pending() {
        Roles.requireDriver();
        return Result.ok(orderMapper.listPending());
    }

    /** 司机：进行中的订单 */
    @GetMapping("/current")
    public Result<Order> current() {
        Roles.requireDriver();
        return Result.ok(orderMapper.findCurrentByDriver(TokenContext.getUserId()));
    }

    /** 乘客钱包信息 */
    @GetMapping("/wallet")
    public Result<Map<String, Object>> wallet() {
        Roles.requirePassenger();
        Integer uid = TokenContext.getUserId();
        Passenger p = passengerMapper.findById(uid);
        Map<String, Object> m = new HashMap<>();
        m.put("balance", p.getBalance());
        m.put("totalConsume", walletMapper.totalConsume(uid));
        m.put("records", walletMapper.listByUser("P", uid, 20));
        return Result.ok(m);
    }

    /** 充值 */
    @PostMapping("/recharge")
    @Transactional(rollbackFor = Exception.class)
    public Result<BigDecimal> recharge(@RequestBody Map<String, Object> body) {
        Roles.requirePassenger();
        Integer uid = TokenContext.getUserId();
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("充值金额必须大于0");
        }
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            throw new BizException("单次充值金额不能超过 10000 元");
        }
        passengerMapper.addBalance(uid, amount);
        Passenger p = passengerMapper.findById(uid);
        WalletRecord r = new WalletRecord();
        r.setUserType("P");
        r.setUserId(uid);
        r.setType(1);
        r.setAmount(amount);
        r.setBalanceAfter(p.getBalance());
        r.setRemark("余额充值");
        walletMapper.insert(r);
        return Result.ok(p.getBalance());
    }

    /** 我的投诉 */
    @GetMapping("/complaints")
    public Result<List<Complaint>> myComplaints() {
        Roles.requirePassenger();
        return Result.ok(complaintMapper.listByPassenger(TokenContext.getUserId()));
    }

    /** 提交投诉 */
    @PostMapping("/complaints")
    public Result<Void> addComplaint(@RequestBody Map<String, Object> body) {
        Roles.requirePassenger();
        Complaint c = new Complaint();
        c.setPassengerId(TokenContext.getUserId());
        c.setOrderId(body.get("orderId") == null ? null : Integer.valueOf(body.get("orderId").toString()));
        c.setDriverId(body.get("driverId") == null ? null : Integer.valueOf(body.get("driverId").toString()));
        c.setType((String) body.get("type"));
        c.setContent((String) body.get("content"));
        complaintMapper.insert(c);
        return Result.ok();
    }

    /** 司机收到的评价 */
    @GetMapping("/driver-evaluations")
    public Result<List<Evaluation>> driverEvaluations() {
        Roles.requireDriver();
        return Result.ok(evaluationMapper.listByDriver(TokenContext.getUserId(), 20));
    }
}

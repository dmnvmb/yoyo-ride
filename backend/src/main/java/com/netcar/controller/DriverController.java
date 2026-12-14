package com.netcar.controller;

import com.netcar.common.Result;
import com.netcar.common.Roles;
import com.netcar.common.TokenContext;
import com.netcar.entity.Driver;
import com.netcar.entity.Vehicle;
import com.netcar.mapper.DriverMapper;
import com.netcar.mapper.EvaluationMapper;
import com.netcar.mapper.OrderMapper;
import com.netcar.mapper.VehicleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 司机端接口
 */
@RestController
@RequestMapping("/api/driver")
public class DriverController {

    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private VehicleMapper vehicleMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private EvaluationMapper evaluationMapper;

    @GetMapping("/profile")
    public Result<Map<String, Object>> profile() {
        Roles.requireDriver();
        Integer uid = TokenContext.getUserId();
        Driver driver = driverMapper.findDetail(uid);
        driver.setPassword(null);
        Vehicle vehicle = vehicleMapper.findByDriverId(uid);
        Map<String, Object> m = new HashMap<>();
        m.put("driver", driver);
        m.put("vehicle", vehicle);
        return Result.ok(m);
    }

    /** 出车 / 收车 */
    @PostMapping("/online")
    public Result<Void> online(@RequestBody Map<String, Object> body) {
        Roles.requireDriver();
        driverMapper.updateOnline(TokenContext.getUserId(),
                Integer.valueOf(body.get("online").toString()));
        return Result.ok();
    }

    /** 司机首页统计 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Roles.requireDriver();
        Integer uid = TokenContext.getUserId();
        Driver driver = driverMapper.findById(uid);
        Map<String, Object> m = new HashMap<>();
        m.put("incomeToday", orderMapper.driverIncomeToday(uid));
        m.put("incomeTotal", orderMapper.driverIncomeTotal(uid));
        m.put("ordersToday", orderMapper.driverOrdersToday(uid));
        m.put("balance", driver.getBalance());
        m.put("rating", driver.getRating());
        m.put("totalOrders", driver.getTotalOrders());
        m.put("online", driver.getOnline());
        m.put("pendingCount", orderMapper.listPending().size());
        m.put("serviceScore", evaluationMapper.avgScore());
        return Result.ok(m);
    }

    /** 近 N 天收入趋势 */
    @GetMapping("/trend")
    public Result<Object> trend(@RequestParam(defaultValue = "7") int days) {
        Roles.requireDriver();
        return Result.ok(orderMapper.driverTrend(TokenContext.getUserId(), days));
    }
}

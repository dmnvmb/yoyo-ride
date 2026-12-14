package com.netcar.controller;

import com.netcar.common.BizException;
import com.netcar.common.PageResult;
import com.netcar.common.Result;
import com.netcar.common.Roles;
import com.netcar.common.TokenContext;
import com.netcar.entity.*;
import com.netcar.mapper.*;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理后台接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private PassengerMapper passengerMapper;
    @Autowired
    private VehicleMapper vehicleMapper;
    @Autowired
    private CarTypeMapper carTypeMapper;
    @Autowired
    private ComplaintMapper complaintMapper;
    @Autowired
    private EvaluationMapper evaluationMapper;
    @Autowired
    private NoticeMapper noticeMapper;

    private void checkAdmin() {
        Roles.requireAdmin();
    }

    /** 数据看板 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        checkAdmin();
        Map<String, Object> m = new HashMap<>();
        m.put("passengerCount", passengerMapper.countAll());
        m.put("driverCount", driverMapper.countAll());
        m.put("driverApproved", driverMapper.countApproved());
        m.put("driverPending", driverMapper.countPending());
        m.put("orderCount", orderMapper.countTotal());
        m.put("orderToday", orderMapper.countToday());
        m.put("amountToday", orderMapper.sumTodayAmount());
        m.put("amountMonth", orderMapper.sumMonthAmount());
        m.put("amountTotal", orderMapper.sumTotalAmount());
        m.put("complaintPending", complaintMapper.countPending());
        m.put("avgScore", evaluationMapper.avgScore());
        m.put("evaluationCount", evaluationMapper.countAll());
        m.put("statusCount", statusStat());
        m.put("trend", orderMapper.trend(14));
        m.put("carTypeStat", carTypeMapper.countByType());
        m.put("scoreStat", evaluationMapper.scoreDistribution());
        m.put("topDrivers", orderMapper.topDrivers());
        m.put("hotStarts", orderMapper.hotStarts());
        m.put("hourStat", orderMapper.hourDistribution());
        return Result.ok(m);
    }

    private Map<String, Object> statusStat() {
        Map<String, Object> s = new HashMap<>();
        s.put("waiting", orderMapper.countByStatus(0));
        s.put("accepted", orderMapper.countByStatus(1));
        s.put("running", orderMapper.countByStatus(2));
        s.put("finished", orderMapper.countByStatus(3));
        s.put("canceled", orderMapper.countByStatus(4));
        return s;
    }

    /* ---------------- 司机管理 ---------------- */

    @GetMapping("/drivers")
    public Result<PageResult<Driver>> drivers(@RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) String keyword,
                                              @RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        checkAdmin();
        int offset = (page - 1) * size;
        List<Driver> rows = driverMapper.page(status, keyword, offset, size);
        rows.forEach(d -> d.setPassword(null));
        return Result.ok(new PageResult<>(driverMapper.count(status, keyword), rows, page, size));
    }

    /** 司机资质审核 */
    @PostMapping("/drivers/{id}/audit")
    public Result<Void> audit(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        checkAdmin();
        driverMapper.audit(id, Integer.valueOf(body.get("status").toString()),
                (String) body.getOrDefault("remark", ""));
        return Result.ok();
    }

    @GetMapping("/vehicles")
    public Result<List<Vehicle>> vehicles() {
        checkAdmin();
        return Result.ok(vehicleMapper.listAll());
    }

    /* ---------------- 乘客管理 ---------------- */

    @GetMapping("/passengers")
    public Result<PageResult<Passenger>> passengers(@RequestParam(required = false) String keyword,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        checkAdmin();
        int offset = (page - 1) * size;
        List<Passenger> rows = passengerMapper.page(keyword, offset, size);
        rows.forEach(p -> p.setPassword(null));
        return Result.ok(new PageResult<>(passengerMapper.count(keyword), rows, page, size));
    }

    @PostMapping("/passengers/{id}/status")
    public Result<Void> passengerStatus(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        checkAdmin();
        passengerMapper.updateStatus(id, Integer.valueOf(body.get("status").toString()));
        return Result.ok();
    }

    /* ---------------- 订单管理 ---------------- */

    @GetMapping("/orders")
    public Result<PageResult<Order>> orders(@RequestParam(required = false) Integer status,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        checkAdmin();
        // PageHelper 通过 ThreadLocal 传递分页参数，自动改写紧随其后的第一条 MyBatis 查询
        PageHelper.startPage(page, size);
        List<Order> rows = orderMapper.pageAllByHelper(status, keyword);
        PageInfo<Order> info = new PageInfo<>(rows);
        return Result.ok(new PageResult<>(info.getTotal(), rows, page, size));
    }

    /* ---------------- 车型与计价 ---------------- */

    @GetMapping("/car-types")
    public Result<List<CarType>> carTypes() {
        checkAdmin();
        return Result.ok(carTypeMapper.listAll());
    }

    @PostMapping("/car-types")
    @CacheEvict(cacheNames = "carTypes", allEntries = true)
    public Result<Void> addCarType(@RequestBody CarType carType) {
        checkAdmin();
        carTypeMapper.insert(carType);
        return Result.ok();
    }

    @PutMapping("/car-types/{id}")
    @CacheEvict(cacheNames = "carTypes", allEntries = true)
    public Result<Void> updateCarType(@PathVariable Integer id, @RequestBody CarType carType) {
        checkAdmin();
        carType.setId(id);
        carTypeMapper.update(carType);
        return Result.ok();
    }

    @PostMapping("/car-types/{id}/status")
    @CacheEvict(cacheNames = "carTypes", allEntries = true)
    public Result<Void> carTypeStatus(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        checkAdmin();
        carTypeMapper.updateStatus(id, Integer.valueOf(body.get("status").toString()));
        return Result.ok();
    }

    /* ---------------- 投诉处理 ---------------- */

    @GetMapping("/complaints")
    public Result<PageResult<Complaint>> complaints(@RequestParam(required = false) Integer status,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        checkAdmin();
        int offset = (page - 1) * size;
        return Result.ok(new PageResult<>(complaintMapper.count(status),
                complaintMapper.pageAll(status, offset, size), page, size));
    }

    @PostMapping("/complaints/{id}/reply")
    public Result<Void> replyComplaint(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        checkAdmin();
        complaintMapper.reply(id, (String) body.get("reply"));
        return Result.ok();
    }

    /* ---------------- 评价查看 ---------------- */

    @GetMapping("/evaluations")
    public Result<PageResult<Evaluation>> evaluations(@RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size) {
        checkAdmin();
        int offset = (page - 1) * size;
        return Result.ok(new PageResult<>(evaluationMapper.countAll(),
                evaluationMapper.pageAll(offset, size), page, size));
    }

    /* ---------------- 公告管理 ---------------- */

    @GetMapping("/notices")
    public Result<List<Notice>> notices() {
        checkAdmin();
        return Result.ok(noticeMapper.listAll());
    }

    @PostMapping("/notices")
    @CacheEvict(cacheNames = "publishedNotices", allEntries = true)
    public Result<Void> addNotice(@RequestBody Notice notice) {
        checkAdmin();
        if (notice.getPublisher() == null || notice.getPublisher().isEmpty()) {
            notice.setPublisher("运营部");
        }
        noticeMapper.insert(notice);
        return Result.ok();
    }

    @PutMapping("/notices/{id}")
    @CacheEvict(cacheNames = "publishedNotices", allEntries = true)
    public Result<Void> updateNotice(@PathVariable Integer id, @RequestBody Notice notice) {
        checkAdmin();
        notice.setId(id);
        noticeMapper.update(notice);
        return Result.ok();
    }

    @DeleteMapping("/notices/{id}")
    @CacheEvict(cacheNames = "publishedNotices", allEntries = true)
    public Result<Void> deleteNotice(@PathVariable Integer id) {
        checkAdmin();
        noticeMapper.delete(id);
        return Result.ok();
    }
}

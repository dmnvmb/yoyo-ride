package com.netcar.controller;

import com.netcar.common.BizException;
import com.netcar.common.Result;
import com.netcar.common.TokenContext;
import com.netcar.entity.Admin;
import com.netcar.entity.Driver;
import com.netcar.entity.Passenger;
import com.netcar.mapper.AdminMapper;
import com.netcar.mapper.DriverMapper;
import com.netcar.mapper.PassengerMapper;
import com.netcar.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;
    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    private PassengerMapper passengerMapper;
    @Autowired
    private DriverMapper driverMapper;

    /** 三类角色统一登录入口 */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        return Result.ok(authService.login(body.get("role"), body.get("account"), body.get("password")));
    }

    /** 乘客注册 */
    @PostMapping("/register")
    public Result<Passenger> register(@RequestBody Map<String, String> body) {
        Passenger p = authService.register(body.get("phone"), body.get("password"), body.get("nickname"));
        p.setPassword(null);
        return Result.ok(p);
    }

    /** 获取当前登录用户信息 */
    @GetMapping("/me")
    public Result<Object> me() {
        Integer id = TokenContext.getUserId();
        String role = TokenContext.getRole();
        if ("admin".equals(role)) {
            Admin admin = adminMapper.findById(id);
            admin.setPassword(null);
            return Result.ok(admin);
        } else if ("driver".equals(role)) {
            Driver driver = driverMapper.findDetail(id);
            driver.setPassword(null);
            return Result.ok(driver);
        } else if ("passenger".equals(role)) {
            Passenger p = passengerMapper.findById(id);
            p.setPassword(null);
            return Result.ok(p);
        }
        throw new BizException(401, "未登录");
    }
}

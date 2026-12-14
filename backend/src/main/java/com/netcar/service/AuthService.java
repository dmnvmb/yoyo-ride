package com.netcar.service;

import com.netcar.common.BizException;
import com.netcar.entity.Admin;
import com.netcar.entity.Driver;
import com.netcar.entity.Passenger;
import com.netcar.mapper.AdminMapper;
import com.netcar.mapper.DriverMapper;
import com.netcar.mapper.PassengerMapper;
import com.netcar.util.JwtUtil;
import com.netcar.util.MD5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务：三类角色的登录与乘客注册
 */
@Service
public class AuthService {

    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    private PassengerMapper passengerMapper;
    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private JwtUtil jwtUtil;

    public Map<String, Object> login(String role, String account, String password) {
        String pwd = MD5Util.md5(password);
        Map<String, Object> result = new HashMap<>();
        if ("admin".equals(role)) {
            Admin admin = adminMapper.findByUsername(account);
            if (admin == null || !admin.getPassword().equals(pwd)) {
                throw new BizException("账号或密码错误");
            }
            result.put("token", jwtUtil.createToken(admin.getId(), "admin"));
            result.put("role", "admin");
            admin.setPassword(null);
            result.put("user", admin);
        } else if ("passenger".equals(role)) {
            Passenger p = passengerMapper.findByPhone(account);
            if (p == null || !p.getPassword().equals(pwd)) {
                throw new BizException("手机号或密码错误");
            }
            if (p.getStatus() != null && p.getStatus() == 0) {
                throw new BizException("该账号已被冻结，请联系客服");
            }
            result.put("token", jwtUtil.createToken(p.getId(), "passenger"));
            result.put("role", "passenger");
            p.setPassword(null);
            result.put("user", p);
        } else if ("driver".equals(role)) {
            Driver d = driverMapper.findByPhone(account);
            if (d == null || !d.getPassword().equals(pwd)) {
                throw new BizException("手机号或密码错误");
            }
            if (d.getStatus() != null && d.getStatus() == 0) {
                throw new BizException("账号正在审核中，请耐心等待");
            }
            if (d.getStatus() != null && d.getStatus() == 2) {
                throw new BizException("审核未通过：" + d.getAuditRemark());
            }
            if (d.getStatus() != null && d.getStatus() == 3) {
                throw new BizException("账号已被封禁，请联系平台");
            }
            result.put("token", jwtUtil.createToken(d.getId(), "driver"));
            result.put("role", "driver");
            d = driverMapper.findDetail(d.getId());
            d.setPassword(null);
            result.put("user", d);
        } else {
            throw new BizException("未知的登录角色");
        }
        return result;
    }

    public Passenger register(String phone, String password, String nickname) {
        if (phone == null || phone.length() != 11) {
            throw new BizException("请输入正确的手机号");
        }
        if (passengerMapper.findByPhone(phone) != null) {
            throw new BizException("该手机号已注册");
        }
        Passenger p = new Passenger();
        p.setPhone(phone);
        p.setPassword(MD5Util.md5(password));
        p.setNickname(nickname == null || nickname.isEmpty() ? "用户" + phone.substring(7) : nickname);
        p.setGender(1);
        passengerMapper.insert(p);
        return p;
    }
}

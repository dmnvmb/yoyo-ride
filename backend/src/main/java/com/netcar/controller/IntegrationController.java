package com.netcar.controller;

import com.netcar.common.Result;
import com.netcar.common.Roles;
import com.netcar.util.OssUploader;
import com.netcar.util.WeChatPayUtil;
import com.netcar.util.WechatLoginClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 第三方服务集成观测与联调接口：OSS 上传、微信登录、微信支付。
 *
 * <p>全部走可降级的封装类，未配置云凭证时仍能在本地跑通完整调用链，
 * 生产环境只需在 application.yml 打开对应 enabled 并补齐密钥。</p>
 */
@RestController
@RequestMapping("/api/admin/integration")
public class IntegrationController {

    @Autowired
    private OssUploader ossUploader;
    @Autowired
    private WechatLoginClient wechatLoginClient;
    @Autowired
    private WeChatPayUtil weChatPayUtil;

    @GetMapping("/status")
    public Result<Map<String, Object>> status() {
        Roles.requireAdmin();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("ossBackend", ossUploader.backend());
        m.put("wechatLoginBackend", wechatLoginClient.backend());
        m.put("wechatPayBackend", weChatPayUtil.backend());
        m.put("httpClient", "Apache HttpClient 4.5");
        return Result.ok(m);
    }

    /** 演示一次真实的文件写入（OSS 或本地目录），供上传链路验收 */
    @PostMapping("/upload-probe")
    public Result<Map<String, Object>> uploadProbe() {
        Roles.requireAdmin();
        return Result.ok(ossUploader.upload(
                ("yoyo-ride upload probe " + System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8),
                "probe.txt"));
    }

    @PostMapping("/wechat-login-probe")
    public Result<Map<String, Object>> loginProbe(@RequestBody(required = false) Map<String, Object> body) {
        Roles.requireAdmin();
        String code = body == null ? "demo-code" : String.valueOf(body.getOrDefault("code", "demo-code"));
        return Result.ok(wechatLoginClient.code2session(code));
    }

    @PostMapping("/pay-probe")
    public Result<Map<String, Object>> payProbe(@RequestBody(required = false) Map<String, Object> body) {
        Roles.requireAdmin();
        String orderNo = body == null ? "NCPROBE" : String.valueOf(body.getOrDefault("orderNo", "NCPROBE"));
        return Result.ok(weChatPayUtil.prepay(orderNo, new BigDecimal("23.50"), "mock_openid_demo"));
    }
}

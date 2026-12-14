package com.netcar.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 微信小程序登录：通过 {@link HttpClientUtil} 调用微信 code2session 换取 openid。
 * 课程环境无小程序凭证时按 code 生成稳定的模拟 openid，保证登录链路可演示。
 */
@Component
public class WechatLoginClient {

    private static final String URL = "https://api.weixin.qq.com/sns/jscode2session";

    @Value("${netcar.wechat.login.enabled:false}")
    private boolean enabled;
    @Value("${netcar.wechat.login.app-id:}")
    private String appId;
    @Value("${netcar.wechat.login.secret:}")
    private String secret;

    @Autowired
    private HttpClientUtil httpClientUtil;

    public Map<String, Object> code2session(String code) {
        Map<String, Object> res = new LinkedHashMap<>();
        if (!enabled) {
            res.put("backend", "mock");
            res.put("openid", "mock_openid_" + Integer.toHexString(String.valueOf(code).hashCode()));
            return res;
        }
        String url = URL + "?appid=" + appId + "&secret=" + secret
                + "&js_code=" + code + "&grant_type=authorization_code";
        try {
            res.put("backend", "wechat-code2session");
            res.put("response", httpClientUtil.get(url));
        } catch (Exception e) {
            res.put("backend", "wechat-code2session");
            res.put("error", e.getMessage());
        }
        return res;
    }

    public String backend() {
        return enabled ? "wechat-code2session" : "mock";
    }
}

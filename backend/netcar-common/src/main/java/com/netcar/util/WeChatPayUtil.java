package com.netcar.util;

import com.wechat.pay.contrib.apache.httpclient.WechatPayHttpClientBuilder;
import com.wechat.pay.contrib.apache.httpclient.util.PemUtil;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 微信支付 APIv3 封装：用官方 SDK 的 {@link WechatPayHttpClientBuilder} 构造带商户签名的
 * HttpClient，发起 JSAPI 下单。未配置商户证书时走本地模拟，返回可复现的模拟预支付号。
 */
@Component
public class WeChatPayUtil {

    private static final Logger log = LoggerFactory.getLogger(WeChatPayUtil.class);
    private static final String JSAPI_URL = "https://api.mch.weixin.qq.com/v3/pay/transactions/jsapi";

    @Value("${netcar.wechat.pay.enabled:false}")
    private boolean enabled;
    @Value("${netcar.wechat.pay.mch-id:}")
    private String mchId;
    @Value("${netcar.wechat.pay.serial-no:}")
    private String serialNo;
    @Value("${netcar.wechat.pay.private-key-path:}")
    private String privateKeyPath;
    @Value("${netcar.wechat.pay.app-id:}")
    private String appId;
    @Value("${netcar.wechat.pay.notify-url:}")
    private String notifyUrl;

    public Map<String, Object> prepay(String orderNo, BigDecimal amount, String openid) {
        Map<String, Object> res = new LinkedHashMap<>();
        int total = amount.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).intValue();
        if (!enabled) {
            res.put("backend", "mock");
            res.put("prepayId", "MOCK" + orderNo);
            res.put("totalFee", total);
            return res;
        }
        try (FileInputStream in = new FileInputStream(privateKeyPath)) {
            PrivateKey privateKey = PemUtil.loadPrivateKey(in);
            CloseableHttpClient client = WechatPayHttpClientBuilder.create()
                    .withMerchant(mchId, serialNo, privateKey)
                    .build();
            String body = "{\"appid\":\"" + appId + "\",\"mchid\":\"" + mchId
                    + "\",\"description\":\"悠悠网约车行程车费\",\"out_trade_no\":\"" + orderNo
                    + "\",\"notify_url\":\"" + notifyUrl + "\",\"amount\":{\"total\":" + total
                    + ",\"currency\":\"CNY\"},\"payer\":{\"openid\":\"" + openid + "\"}}";
            HttpPost post = new HttpPost(JSAPI_URL);
            post.setHeader("Content-Type", "application/json;charset=UTF-8");
            post.setHeader("Accept", "application/json");
            post.setEntity(new StringEntity(body, StandardCharsets.UTF_8));
            try (CloseableHttpResponse resp = client.execute(post)) {
                String text = EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8);
                res.put("backend", "wechatpay-apiv3");
                res.put("status", resp.getStatusLine().getStatusCode());
                res.put("prepayId", text);
                return res;
            }
        } catch (Exception e) {
            log.error("微信支付预下单失败", e);
            res.put("backend", "wechatpay-apiv3");
            res.put("error", e.getMessage());
            return res;
        }
    }

    public String backend() {
        return enabled ? "wechatpay-apiv3" : "mock";
    }
}

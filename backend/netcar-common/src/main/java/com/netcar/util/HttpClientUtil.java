package com.netcar.util;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Apache HttpClient 封装：供微信登录 code2session、微信支付等外部 HTTP 调用复用，
 * 统一设置连接/读取超时与 UTF-8 编码。
 */
@Component
public class HttpClientUtil {

    private static final int TIMEOUT_MS = 5000;

    public CloseableHttpClient createClient() {
        RequestConfig config = RequestConfig.custom()
                .setConnectTimeout(TIMEOUT_MS)
                .setConnectionRequestTimeout(TIMEOUT_MS)
                .setSocketTimeout(TIMEOUT_MS)
                .build();
        return HttpClients.custom().setDefaultRequestConfig(config).build();
    }

    public String get(String url) throws IOException {
        try (CloseableHttpClient client = createClient();
             CloseableHttpResponse resp = client.execute(new HttpGet(url))) {
            return EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8);
        }
    }

    public String postJson(String url, String json) throws IOException {
        HttpPost post = new HttpPost(url);
        post.setHeader("Content-Type", "application/json;charset=UTF-8");
        post.setHeader("Accept", "application/json");
        post.setEntity(new StringEntity(json, StandardCharsets.UTF_8));
        try (CloseableHttpClient client = createClient();
             CloseableHttpResponse resp = client.execute(post)) {
            return EntityUtils.toString(resp.getEntity(), StandardCharsets.UTF_8);
        }
    }
}

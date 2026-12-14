package com.netcar.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 阿里云 OSS 与本地文件存储的开关配置。
 *
 * <p>未配置密钥时 enabled=false，文件落到本地目录并返回本地 URL，
 * 保证课程演示环境无需云账号也能跑通上传流程。</p>
 */
@Component
@ConfigurationProperties(prefix = "netcar.oss")
public class OssProperties {

    private boolean enabled = false;
    private String endpoint = "oss-cn-guangzhou.aliyuncs.com";
    private String accessKeyId;
    private String accessKeySecret;
    private String bucketName = "yoyo-ride";
    private String localDir = "upload";
    private String localBaseUrl = "/upload";

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getAccessKeyId() {
        return accessKeyId;
    }

    public void setAccessKeyId(String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public String getAccessKeySecret() {
        return accessKeySecret;
    }

    public void setAccessKeySecret(String accessKeySecret) {
        this.accessKeySecret = accessKeySecret;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public String getLocalDir() {
        return localDir;
    }

    public void setLocalDir(String localDir) {
        this.localDir = localDir;
    }

    public String getLocalBaseUrl() {
        return localBaseUrl;
    }

    public void setLocalBaseUrl(String localBaseUrl) {
        this.localBaseUrl = localBaseUrl;
    }
}

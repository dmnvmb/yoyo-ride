package com.netcar.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.netcar.common.BizException;
import com.netcar.config.OssProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传：阿里云 OSS SDK 上传，未配置密钥时降级为本地目录存储。
 *
 * <p>行程凭证、司机证件等图片走这里；返回统一的访问 URL，业务侧不感知存储后端。</p>
 */
@Component
public class OssUploader {

    private static final Logger log = LoggerFactory.getLogger(OssUploader.class);

    @Autowired
    private OssProperties props;

    public Map<String, Object> upload(byte[] data, String originalName) {
        if (data == null || data.length == 0) {
            throw new BizException("上传内容为空");
        }
        String suffix = suffixOf(originalName);
        String key = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                + "/" + UUID.randomUUID().toString().replace("-", "") + suffix;
        Map<String, Object> res = new LinkedHashMap<>();
        if (props.isEnabled()) {
            OSS client = new OSSClientBuilder().build(props.getEndpoint(),
                    props.getAccessKeyId(), props.getAccessKeySecret());
            try {
                client.putObject(props.getBucketName(), key, new ByteArrayInputStream(data));
                String url = "https://" + props.getBucketName() + "." + props.getEndpoint() + "/" + key;
                res.put("backend", "aliyun-oss");
                res.put("url", url);
                res.put("key", key);
                return res;
            } finally {
                client.shutdown();
            }
        }
        try {
            File dir = new File(props.getLocalDir());
            if (!dir.exists() && !dir.mkdirs()) {
                throw new BizException("本地上传目录创建失败");
            }
            File target = new File(dir, key.replace('/', '_'));
            Files.write(target.toPath(), data);
            res.put("backend", "local");
            res.put("url", props.getLocalBaseUrl() + "/" + target.getName());
            res.put("key", key);
            return res;
        } catch (Exception e) {
            log.error("本地文件保存失败", e);
            throw new BizException("文件保存失败");
        }
    }

    public String backend() {
        return props.isEnabled() ? "aliyun-oss" : "local";
    }

    private String suffixOf(String name) {
        if (name == null) {
            return "";
        }
        int i = name.lastIndexOf('.');
        return i < 0 ? "" : name.substring(i).replaceAll("[^a-zA-Z0-9.]", "");
    }
}

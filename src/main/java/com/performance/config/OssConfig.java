package com.performance.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OSS配置类
 */
@Configuration
public class OssConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(OssConfig.class);
    
    @Value("${oss.endpoint:https://oss-cn-hangzhou.aliyuncs.com}")
    private String endpoint;
    
    @Value("${oss.accessKeyId:your-access-key-id}")
    private String accessKeyId;
    
    @Value("${oss.accessKeySecret:your-access-key-secret}")
    private String accessKeySecret;
    
    @Value("${oss.bucketName:your-bucket-name}")
    private String bucketName;
    
    @Value("${oss.region:cn-hangzhou}")
    private String region;
    
    @Bean
    public OSS ossClient() {
        // 检查是否配置了真实的OSS凭据
        if (!"your-access-key-id".equals(accessKeyId) && 
            accessKeyId != null && 
            !accessKeyId.isEmpty() && 
            !"your-access-key-secret".equals(accessKeySecret) &&
            accessKeySecret != null && 
            !accessKeySecret.isEmpty()) {
            
            try {
                OSS client = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
                logger.info("Successfully created OSS client for endpoint: {}", endpoint);
                return client;
            } catch (Exception e) {
                logger.error("Failed to create OSS client, will return null", e);
                return null;
            }
        } else {
            logger.warn("OSS credentials not configured properly, returning null client. " +
                       "Please set oss.accessKeyId and oss.accessKeySecret in application.yml");
            return null;
        }
    }
    
    public String getEndpoint() {
        return endpoint;
    }
    
    public String getAccessKeyId() {
        return accessKeyId;
    }
    
    public String getAccessKeySecret() {
        return accessKeySecret;
    }
    
    public String getBucketName() {
        return bucketName;
    }
    
    public String getRegion() {
        return region;
    }
}



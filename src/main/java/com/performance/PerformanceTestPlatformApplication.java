package com.performance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 性能测试平台主应用类
 * 
 * @author Performance Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class PerformanceTestPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(PerformanceTestPlatformApplication.class, args);
        System.out.println("🚀 性能测试平台启动成功！");
        System.out.println("📊 访问地址: http://localhost:8080");
        System.out.println("📚 API文档: http://localhost:8080/swagger-ui/");
        System.out.println("📈 监控面板: http://localhost:8080/actuator");
    }
}
package com.performance;

import com.performance.service.TaskExecutionHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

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

    @Autowired
    private ApplicationContext applicationContext;
    
    // 使用TaskExecutionHelper替代直接依赖TaskQueueService
    @Autowired
    private TaskExecutionHelper taskExecutionHelper;

    public static void main(String[] args) {
        SpringApplication.run(PerformanceTestPlatformApplication.class, args);
        System.out.println("🚀 性能测试平台启动成功！");
        System.out.println("📊 访问地址: http://localhost:8080");
        System.out.println("📚 API文档: http://localhost:8080/swagger-ui/");
        System.out.println("📈 监控面板: http://localhost:8080/actuator");
    }
    
    @PostConstruct
    public void startTaskQueueConsumer() {
        // 使用TaskExecutionHelper启动队列消费者
        taskExecutionHelper.startConsumer();
    }
    
    @PreDestroy
    public void stopTaskQueueConsumer() {
        // 使用TaskExecutionHelper停止队列消费者
        taskExecutionHelper.stopConsumer();
    }
}
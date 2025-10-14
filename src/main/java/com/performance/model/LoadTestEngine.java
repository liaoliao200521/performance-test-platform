package com.performance.model;

/**
 * 压测引擎枚举类
 */
public enum LoadTestEngine {
    
    JMETER("JMeter", "Apache JMeter - 开源的性能测试工具"),
    GATLING("Gatling", "Gatling - 基于Scala的高性能负载测试工具"),
    K6("K6", "K6 - 现代化的JavaScript负载测试工具"),
    ARTILLERY("Artillery", "Artillery - Node.js负载测试工具"),
    LOCUST("Locust", "Locust - Python编写的分布式负载测试工具"),
    WRK("WRK", "WRK - 现代化的HTTP基准测试工具"),
    APACHE_BENCH("Apache Bench", "Apache Bench - Apache HTTP服务器基准测试工具"),
    CUSTOM("Custom", "自定义压测引擎");
    
    private final String name;
    private final String description;
    
    LoadTestEngine(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    @Override
    public String toString() {
        return name;
    }
}






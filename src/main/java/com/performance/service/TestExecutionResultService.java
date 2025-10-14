package com.performance.service;

import com.performance.model.TestExecutionResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 测试执行结果服务接口
 * 提供测试执行结果的业务逻辑处理
 */
public interface TestExecutionResultService {
    
    /**
     * 保存测试执行结果
     */
    TestExecutionResult saveResult(TestExecutionResult result);
    
    /**
     * 批量保存测试执行结果
     */
    List<TestExecutionResult> saveResults(List<TestExecutionResult> results);
    
    /**
     * 根据ID查找测试执行结果
     */
    Optional<TestExecutionResult> findById(Long id);
    
    /**
     * 根据执行ID查找测试执行结果
     */
    Optional<TestExecutionResult> findByExecutionId(String executionId);
    
    /**
     * 根据测试场景查找执行结果
     */
    List<TestExecutionResult> findByTestScenario(String testScenario);
    
    /**
     * 根据测试场景分页查找执行结果
     */
    Page<TestExecutionResult> findByTestScenario(String testScenario, Pageable pageable);
    
    /**
     * 根据执行状态查找结果
     */
    List<TestExecutionResult> findByExecutionStatus(TestExecutionResult.ExecutionStatus executionStatus);
    
    /**
     * 根据执行状态分页查找结果
     */
    Page<TestExecutionResult> findByExecutionStatus(TestExecutionResult.ExecutionStatus executionStatus, Pageable pageable);
    
    /**
     * 查找指定时间范围内的执行结果
     */
    List<TestExecutionResult> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 分页查找指定时间范围内的执行结果
     */
    Page<TestExecutionResult> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
    
    /**
     * 查找正在运行的执行
     */
    List<TestExecutionResult> findRunningExecutions();
    
    /**
     * 查找已完成的执行
     */
    List<TestExecutionResult> findCompletedExecutions();
    
    /**
     * 查找失败的执行
     */
    List<TestExecutionResult> findFailedExecutions();
    
    /**
     * 查找最新的N个执行结果
     */
    Page<TestExecutionResult> findLatestExecutions(Pageable pageable);
    
    /**
     * 查找指定场景的最新执行结果
     */
    Optional<TestExecutionResult> findLatestByTestScenario(String testScenario);
    
    /**
     * 查找性能最好的执行结果（基于平均响应时间）
     */
    Page<TestExecutionResult> findBestPerformanceByResponseTime(Pageable pageable);
    
    /**
     * 查找性能最好的执行结果（基于TPS）
     */
    Page<TestExecutionResult> findBestPerformanceByTps(Pageable pageable);
    
    /**
     * 查找错误率最低的执行结果
     */
    Page<TestExecutionResult> findBestPerformanceByErrorRate(Pageable pageable);
    
    /**
     * 获取指定场景的性能趋势数据
     */
    List<TestExecutionResult> getPerformanceTrendByScenario(String testScenario, 
                                                           LocalDateTime startTime, 
                                                           LocalDateTime endTime);
    
    /**
     * 获取性能摘要统计
     */
    PerformanceSummary getPerformanceSummary(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取响应时间分布统计
     */
    ResponseTimeDistribution getResponseTimeDistribution();
    
    /**
     * 获取指定场景的性能对比数据
     */
    List<TestExecutionResult> getPerformanceComparisonData(String testScenario, 
                                                          List<String> executionIds);
    
    /**
     * 更新执行结果状态
     */
    void updateExecutionStatus(String executionId, 
                              TestExecutionResult.ExecutionStatus status, 
                              String notes);
    
    /**
     * 更新执行结果的性能指标
     */
    void updatePerformanceMetrics(String executionId,
                                 Long totalRequests,
                                 Long successfulRequests,
                                 Long failedRequests,
                                 Double avgResponseTime,
                                 Double avgTps);
    
    /**
     * 完成执行
     */
    void completeExecution(String executionId);
    
    /**
     * 失败执行
     */
    void failExecution(String executionId, String reason);
    
    /**
     * 取消执行
     */
    void cancelExecution(String executionId);
    
    /**
     * 删除指定执行结果
     */
    void deleteById(Long id);
    
    /**
     * 根据执行ID删除执行结果
     */
    void deleteByExecutionId(String executionId);
    
    /**
     * 清理过期数据
     */
    void cleanupExpiredData(LocalDateTime cutoffTime);
    
    /**
     * 复杂查询执行结果
     */
    Page<TestExecutionResult> searchResults(TestExecutionSearchCriteria criteria, Pageable pageable);
    
    /**
     * 性能摘要统计类
     */
    class PerformanceSummary {
        private Double avgResponseTime;
        private Double avgTps;
        private Double avgErrorRate;
        private Double minResponseTime;
        private Double maxResponseTime;
        private Double minTps;
        private Double maxTps;
        private Long executionCount;
        
        // 构造函数
        public PerformanceSummary() {}
        
        public PerformanceSummary(Double avgResponseTime, Double avgTps, Double avgErrorRate,
                                Double minResponseTime, Double maxResponseTime,
                                Double minTps, Double maxTps, Long executionCount) {
            this.avgResponseTime = avgResponseTime;
            this.avgTps = avgTps;
            this.avgErrorRate = avgErrorRate;
            this.minResponseTime = minResponseTime;
            this.maxResponseTime = maxResponseTime;
            this.minTps = minTps;
            this.maxTps = maxTps;
            this.executionCount = executionCount;
        }
        
        // Getters and Setters
        public Double getAvgResponseTime() { return avgResponseTime; }
        public void setAvgResponseTime(Double avgResponseTime) { this.avgResponseTime = avgResponseTime; }
        
        public Double getAvgTps() { return avgTps; }
        public void setAvgTps(Double avgTps) { this.avgTps = avgTps; }
        
        public Double getAvgErrorRate() { return avgErrorRate; }
        public void setAvgErrorRate(Double avgErrorRate) { this.avgErrorRate = avgErrorRate; }
        
        public Double getMinResponseTime() { return minResponseTime; }
        public void setMinResponseTime(Double minResponseTime) { this.minResponseTime = minResponseTime; }
        
        public Double getMaxResponseTime() { return maxResponseTime; }
        public void setMaxResponseTime(Double maxResponseTime) { this.maxResponseTime = maxResponseTime; }
        
        public Double getMinTps() { return minTps; }
        public void setMinTps(Double minTps) { this.minTps = minTps; }
        
        public Double getMaxTps() { return maxTps; }
        public void setMaxTps(Double maxTps) { this.maxTps = maxTps; }
        
        public Long getExecutionCount() { return executionCount; }
        public void setExecutionCount(Long executionCount) { this.executionCount = executionCount; }
    }
    
    /**
     * 响应时间分布统计类
     */
    class ResponseTimeDistribution {
        private Long excellent; // <= 100ms
        private Long good;      // 101-500ms
        private Long fair;      // 501-1000ms
        private Long poor;      // 1001-3000ms
        private Long bad;       // > 3000ms
        
        // 构造函数
        public ResponseTimeDistribution() {}
        
        public ResponseTimeDistribution(Long excellent, Long good, Long fair, Long poor, Long bad) {
            this.excellent = excellent;
            this.good = good;
            this.fair = fair;
            this.poor = poor;
            this.bad = bad;
        }
        
        // Getters and Setters
        public Long getExcellent() { return excellent; }
        public void setExcellent(Long excellent) { this.excellent = excellent; }
        
        public Long getGood() { return good; }
        public void setGood(Long good) { this.good = good; }
        
        public Long getFair() { return fair; }
        public void setFair(Long fair) { this.fair = fair; }
        
        public Long getPoor() { return poor; }
        public void setPoor(Long poor) { this.poor = poor; }
        
        public Long getBad() { return bad; }
        public void setBad(Long bad) { this.bad = bad; }
        
        /**
         * 获取总执行数
         */
        public Long getTotalExecutions() {
            return (excellent != null ? excellent : 0L) +
                   (good != null ? good : 0L) +
                   (fair != null ? fair : 0L) +
                   (poor != null ? poor : 0L) +
                   (bad != null ? bad : 0L);
        }
    }
    
    /**
     * 测试执行结果搜索条件类
     */
    class TestExecutionSearchCriteria {
        private String testScenario;
        private TestExecutionResult.ExecutionStatus executionStatus;
        private String testEnvironment;
        private String executionEngine;
        private LocalDateTime startTime;
        private LocalDateTime endTime;
        private Double minResponseTime;
        private Double maxResponseTime;
        private Double minTps;
        private Double maxTps;
        
        // 构造函数
        public TestExecutionSearchCriteria() {}
        
        // Getters and Setters
        public String getTestScenario() { return testScenario; }
        public void setTestScenario(String testScenario) { this.testScenario = testScenario; }
        
        public TestExecutionResult.ExecutionStatus getExecutionStatus() { return executionStatus; }
        public void setExecutionStatus(TestExecutionResult.ExecutionStatus executionStatus) { this.executionStatus = executionStatus; }
        
        public String getTestEnvironment() { return testEnvironment; }
        public void setTestEnvironment(String testEnvironment) { this.testEnvironment = testEnvironment; }
        
        public String getExecutionEngine() { return executionEngine; }
        public void setExecutionEngine(String executionEngine) { this.executionEngine = executionEngine; }
        
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        
        public Double getMinResponseTime() { return minResponseTime; }
        public void setMinResponseTime(Double minResponseTime) { this.minResponseTime = minResponseTime; }
        
        public Double getMaxResponseTime() { return maxResponseTime; }
        public void setMaxResponseTime(Double maxResponseTime) { this.maxResponseTime = maxResponseTime; }
        
        public Double getMinTps() { return minTps; }
        public void setMinTps(Double minTps) { this.minTps = minTps; }
        
        public Double getMaxTps() { return maxTps; }
        public void setMaxTps(Double maxTps) { this.maxTps = maxTps; }
    }
}
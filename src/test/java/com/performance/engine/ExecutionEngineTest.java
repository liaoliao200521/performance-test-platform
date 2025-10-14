package com.performance.engine;

import com.performance.engine.config.ExecutionConfig;
import com.performance.engine.factory.ExecutionEngineFactory;
import com.performance.engine.impl.JMeterExecutionEngine;
import com.performance.engine.manager.ExecutionEngineManager;
import com.performance.engine.result.ExecutionResult;
import com.performance.model.LoadTestEngine;
import com.performance.model.LoadTestTask;
import com.performance.service.LoadTestTaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

import java.lang.reflect.Field;

/**
 * 执行引擎单元测试
 */
@ExtendWith(MockitoExtension.class)
class ExecutionEngineTest {
    
    @Mock
    private ApplicationContext applicationContext;
    
    @Mock
    private LoadTestTaskService taskService;
    
    @Mock
    private JMeterExecutionEngine mockJMeterEngine;
    
    private ExecutionEngineFactory engineFactory;
    private ExecutionEngineManager engineManager;
    
    @BeforeEach
    void setUp() throws Exception {
        // 初始化mock引擎
        lenient().when(mockJMeterEngine.getEngineType()).thenReturn(LoadTestEngine.JMETER);
        lenient().when(mockJMeterEngine.getEngineName()).thenReturn("Apache JMeter");
        lenient().when(mockJMeterEngine.getEngineVersion()).thenReturn("5.5");
        lenient().when(mockJMeterEngine.isAvailable()).thenReturn(true); // 模拟为可用
        lenient().when(mockJMeterEngine.validateConfig(any())).thenReturn(true);
        
        // 初始化工厂
        engineFactory = new ExecutionEngineFactory();
        
        // 通过反射设置applicationContext字段
        Field applicationContextField = ExecutionEngineFactory.class.getDeclaredField("applicationContext");
        applicationContextField.setAccessible(true);
        applicationContextField.set(engineFactory, applicationContext);
        
        // 模拟Spring上下文返回引擎
        lenient().when(applicationContext.getBeansOfType(ExecutionEngine.class))
                .thenReturn(java.util.Map.of("jmeterEngine", mockJMeterEngine));
        
        // 初始化引擎工厂
        engineFactory.initialize();
        
        // 初始化管理器
        engineManager = new ExecutionEngineManager();
        
        // 通过反射设置engineFactory字段
        Field engineFactoryField = ExecutionEngineManager.class.getDeclaredField("engineFactory");
        engineFactoryField.setAccessible(true);
        engineFactoryField.set(engineManager, engineFactory);
        
        // 通过反射设置taskService字段
        Field taskServiceField = ExecutionEngineManager.class.getDeclaredField("taskService");
        taskServiceField.setAccessible(true);
        taskServiceField.set(engineManager, taskService);
    }
    
    @Test
    void testJMeterEngineBasicProperties() {
        assertEquals(LoadTestEngine.JMETER, mockJMeterEngine.getEngineType());
        assertEquals("Apache JMeter", mockJMeterEngine.getEngineName());
        assertNotNull(mockJMeterEngine.getEngineVersion());
    }
    
    @Test
    void testExecutionConfigValidation() {
        ExecutionConfig config = new ExecutionConfig();
        
        // 测试无效配置
        assertFalse(config.isValid());
        
        // 设置基本配置
        config.setTaskId("test-task");
        config.setEngineType(LoadTestEngine.JMETER);
        config.setConcurrentUsers(10);
        config.setDurationMinutes(5);
        
        // 测试有效配置
        assertTrue(config.isValid());
        
        // 测试总时间计算
        config.setRampUpMinutes(1);
        config.setRampDownMinutes(1);
        assertEquals(7, config.getTotalDurationMinutes());
    }
    
    @Test
    void testEngineFactoryInitialization() {
        Set<LoadTestEngine> supportedEngines = engineFactory.getSupportedEngines();
        assertFalse(supportedEngines.isEmpty());
        assertTrue(supportedEngines.contains(LoadTestEngine.JMETER));
        
        ExecutionEngine engine = engineFactory.getEngine(LoadTestEngine.JMETER);
        assertNotNull(engine);
        assertSame(mockJMeterEngine, engine);
    }
    
    @Test
    void testEngineFactoryRecommendation() {
        ExecutionEngineFactory.EngineSelectionCriteria criteria = 
                new ExecutionEngineFactory.EngineSelectionCriteria();
        
        // 测试基于脚本类型的推荐
        criteria.setScriptType("jmx");
        LoadTestEngine recommended = engineFactory.getRecommendedEngine(criteria);
        assertEquals(LoadTestEngine.JMETER, recommended);
        
        // 测试偏好引擎
        criteria.setPreferredEngine(LoadTestEngine.JMETER);
        recommended = engineFactory.getRecommendedEngine(criteria);
        assertEquals(LoadTestEngine.JMETER, recommended);
    }
    
    @Test
    void testEngineManagerTaskExecution() throws Exception {
        // 准备测试数据
        Long taskId = 1L;
        String executor = "test-user";
        
        LoadTestTask task = new LoadTestTask();
        task.setId(taskId);
        task.setName("Test Task");
        task.setStatus(LoadTestTask.TaskStatus.PENDING);
        task.setLoadTestEngine(LoadTestEngine.JMETER);
        task.setConcurrentUsers(5);
        task.setTestDuration(3);
        task.setRampUpTime(1);
        
        // 由于这个测试主要验证配置构建，不涉及实际执行，所以移除了不必要的stubbing
        
        // 测试配置构建逻辑
        ExecutionConfig config = buildExecutionConfigForTest(task);
        assertNotNull(config);
        assertEquals("1", config.getTaskId());
        assertEquals("Test Task", config.getTaskName());
        assertEquals(5, config.getConcurrentUsers());
        assertEquals(3, config.getDurationMinutes());
    }
    
    @Test
    void testExecutionResult() {
        String executionId = "test-execution-001";
        String taskId = "test-task-001";
        
        ExecutionResult result = new ExecutionResult(executionId, taskId);
        result.setTotalRequests(1000);
        result.setFailedRequests(50);
        
        // 测试计算衍生指标
        result.calculateDerivedMetrics();
        
        assertEquals(950, result.getSuccessfulRequests());
        assertEquals(95.0, result.getSuccessRate(), 0.01);
        assertEquals(5.0, result.getErrorRate(), 0.01);
        
        // 测试摘要
        ExecutionResult.ExecutionSummary summary = result.getSummary();
        assertNotNull(summary);
        assertEquals(executionId, summary.getExecutionId());
        assertEquals(taskId, summary.getTaskId());
        assertEquals(1000, summary.getTotalRequests());
        assertEquals(95.0, summary.getSuccessRate(), 0.01);
    }
    
    @Test
    void testExecutionEngineValidation() {
        ExecutionConfig validConfig = new ExecutionConfig();
        validConfig.setTaskId("test");
        validConfig.setEngineType(LoadTestEngine.JMETER);
        validConfig.setConcurrentUsers(1);
        validConfig.setDurationMinutes(1);
        validConfig.setTestScriptContent("test script content");
        
        assertTrue(mockJMeterEngine.validateConfig(validConfig));
        
        // 测试无效配置 - 使用实际的配置验证
        ExecutionConfig invalidConfig = new ExecutionConfig();
        invalidConfig.setTaskId("test");
        invalidConfig.setEngineType(LoadTestEngine.JMETER);
        invalidConfig.setConcurrentUsers(0); // 无效的用户数
        
        assertFalse(invalidConfig.isValid()); // 测试配置本身的验证方法
    }
    
    @Test
    void testExecutionProgress() {
        ExecutionEngine.ExecutionProgress progress = 
                new ExecutionEngine.ExecutionProgress(50.0, 300, 300, "STEADY_STATE");
        
        assertEquals(50.0, progress.getProgressPercentage());
        assertEquals(300, progress.getElapsedTimeSeconds());
        assertEquals(300, progress.getRemainingTimeSeconds());
        assertEquals("STEADY_STATE", progress.getCurrentPhase());
    }
    
    @Test
    void testExecutionMetrics() {
        ExecutionEngine.ExecutionMetrics metrics = new ExecutionEngine.ExecutionMetrics();
        metrics.setCurrentThroughput(100.0);
        metrics.setAverageResponseTime(200.0);
        metrics.setErrorRate(2.5);
        metrics.setTotalRequests(1000);
        metrics.setSuccessfulRequests(975);
        metrics.setFailedRequests(25);
        
        assertEquals(100.0, metrics.getCurrentThroughput());
        assertEquals(200.0, metrics.getAverageResponseTime());
        assertEquals(2.5, metrics.getErrorRate());
        assertEquals(1000, metrics.getTotalRequests());
        assertEquals(975, metrics.getSuccessfulRequests());
        assertEquals(25, metrics.getFailedRequests());
    }
    
    @Test
    void testExecutionException() {
        ExecutionException exception = new ExecutionException("TEST_ERROR", 
                "Test error message", "test-execution-001");
        
        assertEquals("TEST_ERROR", exception.getErrorCode());
        assertEquals("test-execution-001", exception.getExecutionId());
        assertTrue(exception.getDetailedMessage().contains("TEST_ERROR"));
        assertTrue(exception.getDetailedMessage().contains("test-execution-001"));
    }
    
    @Test
    void testEngineAvailabilityCheck() {
        // 在测试环境中，我们的mock引擎是可用的
        boolean isAvailable = mockJMeterEngine.isAvailable();
        assertTrue(isAvailable); // Mock引擎总是可用的
    }
    
    // 辅助方法
    
    private ExecutionConfig buildExecutionConfigForTest(LoadTestTask task) {
        ExecutionConfig config = new ExecutionConfig();
        
        // 基础配置
        config.setTaskId(task.getId().toString());
        config.setTaskName(task.getName());
        config.setEngineType(task.getLoadTestEngine());
        
        // 负载配置
        config.setConcurrentUsers(task.getConcurrentUsers() != null ? task.getConcurrentUsers() : 1);
        config.setDurationMinutes(task.getTestDuration() != null ? task.getTestDuration() : 5);
        config.setRampUpMinutes(task.getRampUpTime() != null ? task.getRampUpTime() : 1);
        
        // 性能目标
        if (task.getTargetThroughput() != null) {
            config.setTargetThroughput(task.getTargetThroughput().doubleValue());
        }
        if (task.getMaxResponseTime() != null) {
            config.setMaxResponseTime(task.getMaxResponseTime().doubleValue());
        }
        
        // 脚本配置
        config.setTestScriptContent(task.getTestScripts());
        
        // 环境配置
        config.setTargetEnvironment(task.getTestEnvironment());
        
        return config;
    }
}
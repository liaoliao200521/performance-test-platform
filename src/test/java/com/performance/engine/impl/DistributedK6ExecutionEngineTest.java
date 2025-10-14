package com.performance.engine.impl;

import com.performance.engine.ExecutionEngine;
import com.performance.engine.config.ExecutionConfig;
import com.performance.model.LoadTestEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 分布式K6执行引擎单元测试
 */
@ExtendWith(MockitoExtension.class)
class DistributedK6ExecutionEngineTest {
    
    private DistributedK6ExecutionEngine distributedK6Engine;
    
    @BeforeEach
    void setUp() {
        distributedK6Engine = new DistributedK6ExecutionEngine();
    }
    
    @Test
    void testEngineBasicProperties() {
        assertEquals(LoadTestEngine.K6, distributedK6Engine.getEngineType());
        assertEquals("Distributed K6", distributedK6Engine.getEngineName());
        assertNotNull(distributedK6Engine.getEngineVersion());
        assertTrue(distributedK6Engine.getEngineVersion().contains("Distributed"));
    }
    
    @Test
    void testNodeManagement() {
        // 测试节点注册
        distributedK6Engine.registerNode("node-1", "localhost:8081");
        distributedK6Engine.registerNode("node-2", "localhost:8082");
        
        // 测试获取注册节点
        var nodes = distributedK6Engine.getRegisteredNodes();
        assertEquals(2, nodes.size());
        assertTrue(nodes.containsKey("node-1"));
        assertTrue(nodes.containsKey("node-2"));
        assertEquals("localhost:8081", nodes.get("node-1"));
        assertEquals("localhost:8082", nodes.get("node-2"));
        
        // 测试节点可用性
        assertTrue(distributedK6Engine.isNodeAvailable("node-1"));
        assertTrue(distributedK6Engine.isNodeAvailable("node-2"));
        assertFalse(distributedK6Engine.isNodeAvailable("node-3"));
        
        // 测试节点注销
        distributedK6Engine.unregisterNode("node-1");
        nodes = distributedK6Engine.getRegisteredNodes();
        assertEquals(1, nodes.size());
        assertFalse(distributedK6Engine.isNodeAvailable("node-1"));
        assertTrue(distributedK6Engine.isNodeAvailable("node-2"));
    }
    
    @Test
    void testExecutionConfigValidation() {
        ExecutionConfig config = new ExecutionConfig();
        
        // 测试无效配置（缺少脚本）
        config.setTaskId("test-task");
        config.setEngineType(LoadTestEngine.K6);
        config.setConcurrentUsers(10);
        config.setDurationMinutes(5);
        
        // 不启用分布式执行时应该验证通过
        assertTrue(distributedK6Engine.validateConfig(config));
        
        // 启用分布式执行但没有节点时应该验证失败
        config.setEnableDistributedExecution(true);
        config.setLoadGeneratorCount(2);
        assertFalse(distributedK6Engine.validateConfig(config));
        
        // 注册节点后应该验证通过
        distributedK6Engine.registerNode("node-1", "localhost:8081");
        assertTrue(distributedK6Engine.validateConfig(config));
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
}
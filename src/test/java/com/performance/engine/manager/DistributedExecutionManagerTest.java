package com.performance.engine.manager;

import com.performance.config.DistributedExecutionConfig;
import com.performance.engine.ExecutionEngine;
import com.performance.engine.ExecutionException;
import com.performance.engine.config.ExecutionConfig;
import com.performance.engine.factory.ExecutionEngineFactory;
import com.performance.engine.impl.DistributedK6ExecutionEngine;
import com.performance.model.LoadTestEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 分布式执行管理器单元测试
 */
@ExtendWith(MockitoExtension.class)
class DistributedExecutionManagerTest {
    
    @Mock
    private ExecutionEngineFactory engineFactory;
    
    @Mock
    private DistributedK6ExecutionEngine mockDistributedK6Engine;
    
    private DistributedExecutionManager distributedExecutionManager;
    private DistributedExecutionConfig distributedExecutionConfig;
    
    @BeforeEach
    void setUp() {
        // 初始化配置
        distributedExecutionConfig = new DistributedExecutionConfig();
        distributedExecutionConfig.setEnabled(true);
        distributedExecutionConfig.setDefaultLoadGeneratorCount(3);
        distributedExecutionConfig.setNodeRegistrationMode("static");
        
        DistributedExecutionConfig.DistributedNode node1 = new DistributedExecutionConfig.DistributedNode();
        node1.setId("node-1");
        node1.setAddress("localhost:8081");
        
        DistributedExecutionConfig.DistributedNode node2 = new DistributedExecutionConfig.DistributedNode();
        node2.setId("node-2");
        node2.setAddress("localhost:8082");
        
        distributedExecutionConfig.setStaticNodes(List.of(node1, node2));
        
        // 初始化mock引擎
        when(mockDistributedK6Engine.getEngineType()).thenReturn(LoadTestEngine.K6);
        when(mockDistributedK6Engine.getEngineName()).thenReturn("Distributed K6");
        when(mockDistributedK6Engine.isAvailable()).thenReturn(true);
        
        // 初始化工厂
        when(engineFactory.getEngine(LoadTestEngine.K6)).thenReturn(mockDistributedK6Engine);
        when(engineFactory.getSupportedEngines()).thenReturn(
                java.util.Set.of(LoadTestEngine.K6));
        
        // 初始化管理器
        distributedExecutionManager = new DistributedExecutionManager();
        
        // 通过反射设置依赖
        try {
            java.lang.reflect.Field engineFactoryField = 
                    DistributedExecutionManager.class.getDeclaredField("engineFactory");
            engineFactoryField.setAccessible(true);
            engineFactoryField.set(distributedExecutionManager, engineFactory);
            
            java.lang.reflect.Field configField = 
                    DistributedExecutionManager.class.getDeclaredField("distributedExecutionConfig");
            configField.setAccessible(true);
            configField.set(distributedExecutionManager, distributedExecutionConfig);
            
            // 调用初始化方法
            distributedExecutionManager.initialize();
        } catch (Exception e) {
            fail("Failed to set up test: " + e.getMessage());
        }
    }
    
    @Test
    void testNodeRegistration() {
        // 测试静态节点注册
        var nodes = distributedExecutionManager.getRegisteredNodes();
        assertEquals(2, nodes.size());
        assertTrue(nodes.containsKey("node-1"));
        assertTrue(nodes.containsKey("node-2"));
        
        // 测试节点可用性
        assertTrue(distributedExecutionManager.isNodeAvailable("node-1"));
        assertTrue(distributedExecutionManager.isNodeAvailable("node-2"));
        assertFalse(distributedExecutionManager.isNodeAvailable("node-3"));
        
        // 测试动态节点注册
        distributedExecutionManager.registerNode("node-3", "localhost:8083");
        nodes = distributedExecutionManager.getRegisteredNodes();
        assertEquals(3, nodes.size());
        assertTrue(distributedExecutionManager.isNodeAvailable("node-3"));
        
        // 测试节点注销
        distributedExecutionManager.unregisterNode("node-3");
        nodes = distributedExecutionManager.getRegisteredNodes();
        assertEquals(2, nodes.size());
        assertFalse(distributedExecutionManager.isNodeAvailable("node-3"));
    }
    
    @Test
    void testDistributedExecutionStart() throws ExecutionException {
        ExecutionConfig config = new ExecutionConfig();
        config.setTaskId("test-task");
        config.setEngineType(LoadTestEngine.K6);
        config.setConcurrentUsers(10);
        config.setDurationMinutes(5);
        config.setEnableDistributedExecution(true);
        config.setLoadGeneratorCount(2);
        
        // 模拟引擎方法
        when(mockDistributedK6Engine.validateConfig(config)).thenReturn(true);
        when(mockDistributedK6Engine.startExecution(config)).thenReturn("exec-001");
        
        // 测试启动分布式执行
        String executionId = distributedExecutionManager.startDistributedExecution(config);
        assertNotNull(executionId);
        assertEquals("exec-001", executionId);
        
        // 验证引擎方法被调用
        verify(mockDistributedK6Engine).prepare(config);
        verify(mockDistributedK6Engine).startExecution(config);
    }
    
    @Test
    void testDistributedExecutionStop() throws ExecutionException {
        ExecutionConfig config = new ExecutionConfig();
        config.setTaskId("test-task");
        config.setEngineType(LoadTestEngine.K6);
        config.setConcurrentUsers(10);
        config.setDurationMinutes(5);
        config.setEnableDistributedExecution(true);
        
        // 模拟引擎方法
        when(mockDistributedK6Engine.validateConfig(config)).thenReturn(true);
        when(mockDistributedK6Engine.startExecution(config)).thenReturn("exec-001");
        
        // 启动执行
        String executionId = distributedExecutionManager.startDistributedExecution(config);
        
        // 测试停止分布式执行
        assertDoesNotThrow(() -> distributedExecutionManager.stopDistributedExecution(executionId));
        
        // 验证引擎方法被调用
        verify(mockDistributedK6Engine).stopExecution(executionId);
    }
    
    @Test
    void testExecutionStatus() throws ExecutionException {
        ExecutionConfig config = new ExecutionConfig();
        config.setTaskId("test-task");
        config.setEngineType(LoadTestEngine.K6);
        config.setConcurrentUsers(10);
        config.setDurationMinutes(5);
        config.setEnableDistributedExecution(true);
        
        // 模拟引擎方法
        when(mockDistributedK6Engine.validateConfig(config)).thenReturn(true);
        when(mockDistributedK6Engine.startExecution(config)).thenReturn("exec-001");
        when(mockDistributedK6Engine.getExecutionStatus("exec-001"))
                .thenReturn(ExecutionEngine.ExecutionStatus.RUNNING);
        
        // 启动执行
        String executionId = distributedExecutionManager.startDistributedExecution(config);
        
        // 测试获取执行状态
        ExecutionEngine.ExecutionStatus status = distributedExecutionManager.getExecutionStatus(executionId);
        assertEquals(ExecutionEngine.ExecutionStatus.RUNNING, status);
    }
    
    @Test
    void testExecutionProgress() throws ExecutionException {
        ExecutionConfig config = new ExecutionConfig();
        config.setTaskId("test-task");
        config.setEngineType(LoadTestEngine.K6);
        config.setConcurrentUsers(10);
        config.setDurationMinutes(5);
        config.setEnableDistributedExecution(true);
        
        // 模拟引擎方法
        when(mockDistributedK6Engine.validateConfig(config)).thenReturn(true);
        when(mockDistributedK6Engine.startExecution(config)).thenReturn("exec-001");
        when(mockDistributedK6Engine.getExecutionProgress("exec-001"))
                .thenReturn(new ExecutionEngine.ExecutionProgress(50.0, 300, 300, "STEADY_STATE"));
        
        // 启动执行
        String executionId = distributedExecutionManager.startDistributedExecution(config);
        
        // 测试获取执行进度
        ExecutionEngine.ExecutionProgress progress = distributedExecutionManager.getExecutionProgress(executionId);
        assertNotNull(progress);
        assertEquals(50.0, progress.getProgressPercentage());
        assertEquals(300, progress.getElapsedTimeSeconds());
        assertEquals(300, progress.getRemainingTimeSeconds());
        assertEquals("STEADY_STATE", progress.getCurrentPhase());
    }
}
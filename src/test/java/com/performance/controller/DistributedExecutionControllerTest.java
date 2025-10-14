package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.engine.manager.DistributedExecutionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 分布式执行控制器单元测试
 */
@ExtendWith(MockitoExtension.class)
class DistributedExecutionControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private DistributedExecutionManager distributedExecutionManager;
    
    private DistributedExecutionController distributedExecutionController;
    
    @BeforeEach
    void setUp() {
        distributedExecutionController = new DistributedExecutionController();
        
        // 通过反射设置依赖
        try {
            java.lang.reflect.Field managerField = 
                    DistributedExecutionController.class.getDeclaredField("distributedExecutionManager");
            managerField.setAccessible(true);
            managerField.set(distributedExecutionController, distributedExecutionManager);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set up test", e);
        }
        
        mockMvc = MockMvcBuilders.standaloneSetup(distributedExecutionController).build();
    }
    
    @Test
    void testRegisterNode() throws Exception {
        // 测试成功注册节点
        mockMvc.perform(post("/api/distributed-execution/nodes/register")
                .param("nodeId", "node-1")
                .param("nodeAddress", "localhost:8081")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("节点注册成功"));
        
        // 验证管理器方法被调用
        verify(distributedExecutionManager).registerNode("node-1", "localhost:8081");
        
        // 测试注册节点失败
        doThrow(new RuntimeException("注册失败"))
                .when(distributedExecutionManager).registerNode("node-2", "localhost:8082");
        
        mockMvc.perform(post("/api/distributed-execution/nodes/register")
                .param("nodeId", "node-2")
                .param("nodeAddress", "localhost:8082")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("节点注册失败: 注册失败"));
    }
    
    @Test
    void testUnregisterNode() throws Exception {
        // 测试成功注销节点
        mockMvc.perform(post("/api/distributed-execution/nodes/unregister")
                .param("nodeId", "node-1")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("节点注销成功"));
        
        // 验证管理器方法被调用
        verify(distributedExecutionManager).unregisterNode("node-1");
        
        // 测试注销节点失败
        doThrow(new RuntimeException("注销失败"))
                .when(distributedExecutionManager).unregisterNode("node-2");
        
        mockMvc.perform(post("/api/distributed-execution/nodes/unregister")
                .param("nodeId", "node-2")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("节点注销失败: 注销失败"));
    }
    
    @Test
    void testGetRegisteredNodes() throws Exception {
        // 准备测试数据
        Map<String, DistributedExecutionManager.DistributedNode> nodes = new HashMap<>();
        DistributedExecutionManager.DistributedNode node1 = new DistributedExecutionManager.DistributedNode("node-1", "localhost:8081");
        nodes.put("node-1", node1);
        
        when(distributedExecutionManager.getRegisteredNodes()).thenReturn(nodes);
        
        // 测试获取注册节点
        mockMvc.perform(get("/api/distributed-execution/nodes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.nodes.node-1.nodeId").value("node-1"))
                .andExpect(jsonPath("$.nodes.node-1.address").value("localhost:8081"));
        
        // 验证管理器方法被调用
        verify(distributedExecutionManager).getRegisteredNodes();
        
        // 测试获取节点列表失败
        when(distributedExecutionManager.getRegisteredNodes())
                .thenThrow(new RuntimeException("获取失败"));
        
        mockMvc.perform(get("/api/distributed-execution/nodes"))
                .andExpect(status().is5xxServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("获取节点列表失败: 获取失败"));
    }
    
    @Test
    void testIsNodeAvailable() throws Exception {
        // 测试节点可用
        when(distributedExecutionManager.isNodeAvailable("node-1")).thenReturn(true);
        
        mockMvc.perform(get("/api/distributed-execution/nodes/{nodeId}/available", "node-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.available").value(true));
        
        // 验证管理器方法被调用
        verify(distributedExecutionManager).isNodeAvailable("node-1");
        
        // 测试节点不可用
        when(distributedExecutionManager.isNodeAvailable("node-2")).thenReturn(false);
        
        mockMvc.perform(get("/api/distributed-execution/nodes/{nodeId}/available", "node-2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.available").value(false));
        
        // 测试检查节点可用性失败
        when(distributedExecutionManager.isNodeAvailable("node-3"))
                .thenThrow(new RuntimeException("检查失败"));
        
        mockMvc.perform(get("/api/distributed-execution/nodes/{nodeId}/available", "node-3"))
                .andExpect(status().is5xxServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("检查节点可用性失败: 检查失败"));
    }
}
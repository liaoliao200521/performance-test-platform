package com.performance.controller;

import com.performance.engine.manager.DistributedExecutionManager;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 分布式执行控制器
 * 提供分布式执行管理的RESTful API接口
 */
@Api(tags = "分布式执行管理")
@RestController
@RequestMapping("/api/distributed-execution")
@CrossOrigin(origins = "*")
public class DistributedExecutionController {
    
    private static final Logger logger = LoggerFactory.getLogger(DistributedExecutionController.class);
    
    @Autowired
    private DistributedExecutionManager distributedExecutionManager;
    
    /**
     * 注册分布式节点
     */
    @ApiOperation("注册分布式节点")
    @PostMapping("/nodes/register")
    public ResponseEntity<?> registerNode(
            @ApiParam("节点ID") @RequestParam String nodeId,
            @ApiParam("节点地址") @RequestParam String nodeAddress) {
        try {
            logger.info("Registering distributed node: {} at {}", nodeId, nodeAddress);
            distributedExecutionManager.registerNode(nodeId, nodeAddress);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "节点注册成功"
            ));
            
        } catch (Exception e) {
            logger.error("Failed to register distributed node: {} at {}", nodeId, nodeAddress, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "节点注册失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 注销分布式节点
     */
    @ApiOperation("注销分布式节点")
    @PostMapping("/nodes/unregister")
    public ResponseEntity<?> unregisterNode(
            @ApiParam("节点ID") @RequestParam String nodeId) {
        try {
            logger.info("Unregistering distributed node: {}", nodeId);
            distributedExecutionManager.unregisterNode(nodeId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "节点注销成功"
            ));
            
        } catch (Exception e) {
            logger.error("Failed to unregister distributed node: {}", nodeId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "节点注销失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取所有注册的节点
     */
    @ApiOperation("获取所有注册的节点")
    @GetMapping("/nodes")
    public ResponseEntity<?> getRegisteredNodes() {
        try {
            Map<String, DistributedExecutionManager.DistributedNode> nodes = 
                    distributedExecutionManager.getRegisteredNodes();
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "nodes", nodes
            ));
            
        } catch (Exception e) {
            logger.error("Failed to get registered nodes", e);
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "获取节点列表失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 检查节点是否可用
     */
    @ApiOperation("检查节点是否可用")
    @GetMapping("/nodes/{nodeId}/available")
    public ResponseEntity<?> isNodeAvailable(
            @ApiParam("节点ID") @PathVariable String nodeId) {
        try {
            boolean available = distributedExecutionManager.isNodeAvailable(nodeId);
            
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "available", available
            ));
            
        } catch (Exception e) {
            logger.error("Failed to check node availability: {}", nodeId, e);
            return ResponseEntity.status(500).body(Map.of(
                    "success", false,
                    "message", "检查节点可用性失败: " + e.getMessage()
            ));
        }
    }
}
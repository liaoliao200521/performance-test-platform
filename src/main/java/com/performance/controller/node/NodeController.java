package com.performance.controller.node;

import com.performance.service.node.NodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

/**
 * 节点控制器
 * 提供节点管理相关的REST API端点
 */
@RestController
@RequestMapping("/api/node")
public class NodeController {
    
    private static final Logger logger = LoggerFactory.getLogger(NodeController.class);
    
    @Autowired
    private NodeService nodeService;
    
    /**
     * 节点注册
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerNode(@RequestBody NodeRegistrationRequest request) {
        logger.info("Received node registration request: {}", request);
        
        boolean success = nodeService.registerNode(request.getNodeId(), request.getAddress());
        Map<String, Object> response = Map.of(
            "success", success,
            "message", success ? "Node registered successfully" : "Failed to register node"
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 节点注销
     */
    @PostMapping("/unregister")
    public ResponseEntity<Map<String, Object>> unregisterNode(@RequestBody NodeIdRequest request) {
        logger.info("Received node unregistration request for: {}", request.getNodeId());
        
        boolean success = nodeService.unregisterNode(request.getNodeId());
        Map<String, Object> response = Map.of(
            "success", success,
            "message", success ? "Node unregistered successfully" : "Failed to unregister node"
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 更新节点心跳
     */
    @PostMapping("/heartbeat")
    public ResponseEntity<Map<String, Object>> updateHeartbeat(@RequestBody NodeIdRequest request) {
        logger.debug("Received heartbeat from node: {}", request.getNodeId());
        
        boolean success = nodeService.updateNodeHeartbeat(request.getNodeId());
        Map<String, Object> response = Map.of(
            "success", success,
            "message", success ? "Heartbeat updated" : "Failed to update heartbeat"
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 接收节点资源指标
     */
    @PostMapping("/metrics/resource")
    public ResponseEntity<Map<String, Object>> receiveResourceMetrics(@RequestBody NodeResourceMetricsRequest request) {
        logger.debug("Received resource metrics from node: {}, execution: {}", 
                request.getNodeId(), request.getExecutionId());
        
        nodeService.receiveNodeResourceMetrics(
            request.getNodeId(), 
            request.getExecutionId(), 
            request.getMetrics()
        );
        
        Map<String, Object> response = Map.of(
            "success", true,
            "message", "Resource metrics received"
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 接收JMeter进程指标
     */
    @PostMapping("/metrics/jmeter")
    public ResponseEntity<Map<String, Object>> receiveJMeterMetrics(@RequestBody NodeJMeterMetricsRequest request) {
        logger.debug("Received JMeter metrics from node: {}, execution: {}, process: {}", 
                request.getNodeId(), request.getExecutionId(), request.getJmeterProcessId());
        
        nodeService.receiveJMeterProcessMetrics(
            request.getNodeId(), 
            request.getExecutionId(), 
            request.getJmeterProcessId(), 
            request.getMetrics()
        );
        
        Map<String, Object> response = Map.of(
            "success", true,
            "message", "JMeter metrics received"
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * 获取节点状态
     */
    @GetMapping("/status/{nodeId}")
    public ResponseEntity<Object> getNodeStatus(@PathVariable String nodeId) {
        logger.info("Received request for node status: {}", nodeId);
        
        NodeService.NodeStatus status = nodeService.getNodeStatus(nodeId);
        if (status == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(status);
    }
    
    /**
     * 获取所有节点状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, NodeService.NodeStatus>> getAllNodeStatuses() {
        logger.info("Received request for all node statuses");
        
        Map<String, NodeService.NodeStatus> statuses = nodeService.getAllNodeStatuses();
        return ResponseEntity.ok(statuses);
    }
    
    /**
     * 获取可用节点列表
     */
    @GetMapping("/available")
    public ResponseEntity<Set<String>> getAvailableNodes() {
        logger.info("Received request for available nodes");
        
        Set<String> availableNodes = nodeService.getAvailableNodeIds();
        return ResponseEntity.ok(availableNodes);
    }
    
    /**
     * 设置节点可用性
     */
    @PostMapping("/availability")
    public ResponseEntity<Map<String, Object>> setNodeAvailability(@RequestBody NodeAvailabilityRequest request) {
        logger.info("Received request to set node {} availability to: {}", 
                request.getNodeId(), request.isAvailable());
        
        nodeService.setNodeAvailability(request.getNodeId(), request.isAvailable());
        
        Map<String, Object> response = Map.of(
            "success", true,
            "message", "Node availability updated"
        );
        
        return ResponseEntity.ok(response);
    }
    
    // 请求体内部类
    public static class NodeRegistrationRequest {
        private String nodeId;
        private String address;
        
        // Getters and Setters
        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
        
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        
        @Override
        public String toString() {
            return "NodeRegistrationRequest{" +
                   "nodeId='" + nodeId + '\'' +
                   ", address='" + address + '\'' +
                   '}';
        }
    }
    
    public static class NodeIdRequest {
        private String nodeId;
        
        // Getters and Setters
        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
    }
    
    public static class NodeResourceMetricsRequest {
        private String nodeId;
        private String executionId;
        private Map<String, Double> metrics;
        
        // Getters and Setters
        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
        
        public String getExecutionId() { return executionId; }
        public void setExecutionId(String executionId) { this.executionId = executionId; }
        
        public Map<String, Double> getMetrics() { return metrics; }
        public void setMetrics(Map<String, Double> metrics) { this.metrics = metrics; }
    }
    
    public static class NodeJMeterMetricsRequest {
        private String nodeId;
        private String executionId;
        private String jmeterProcessId;
        private Map<String, Double> metrics;
        
        // Getters and Setters
        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
        
        public String getExecutionId() { return executionId; }
        public void setExecutionId(String executionId) { this.executionId = executionId; }
        
        public String getJmeterProcessId() { return jmeterProcessId; }
        public void setJmeterProcessId(String jmeterProcessId) { this.jmeterProcessId = jmeterProcessId; }
        
        public Map<String, Double> getMetrics() { return metrics; }
        public void setMetrics(Map<String, Double> metrics) { this.metrics = metrics; }
    }
    
    public static class NodeAvailabilityRequest {
        private String nodeId;
        private boolean available;
        
        // Getters and Setters
        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
        
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
    }
}
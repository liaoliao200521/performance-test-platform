package com.performance.service.node;

import com.performance.engine.manager.DistributedExecutionManager;
import com.performance.model.PerformanceMetric;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 节点服务
 * 提供压测节点管理的核心业务逻辑
 */
@Service
public class NodeService {
    
    private static final Logger logger = LoggerFactory.getLogger(NodeService.class);
    private static final long NODE_TIMEOUT_MS = 60000; // 节点超时时间，60秒
    
    @Autowired
    private DistributedExecutionManager executionManager;
    
    // 节点状态缓存
    private final Map<String, NodeStatus> nodeStatusMap = new ConcurrentHashMap<>();
    
    /**
     * 注册压测节点
     */
    public boolean registerNode(String nodeId, String nodeAddress) {
        try {
            logger.info("Registering node: {} with address: {}", nodeId, nodeAddress);
            
            // 使用分布式执行管理器注册节点
            executionManager.registerNode(nodeId, nodeAddress);
            
            // 初始化节点状态
            NodeStatus status = new NodeStatus(nodeId, nodeAddress);
            nodeStatusMap.put(nodeId, status);
            
            logger.info("Node registered successfully: {}", nodeId);
            return true;
        } catch (Exception e) {
            logger.error("Failed to register node: {}", nodeId, e);
            return false;
        }
    }
    
    /**
     * 注销压测节点
     */
    public boolean unregisterNode(String nodeId) {
        try {
            logger.info("Unregistering node: {}", nodeId);
            
            // 从分布式执行管理器中注销节点
            executionManager.unregisterNode(nodeId);
            
            // 移除节点状态
            nodeStatusMap.remove(nodeId);
            
            logger.info("Node unregistered successfully: {}", nodeId);
            return true;
        } catch (Exception e) {
            logger.error("Failed to unregister node: {}", nodeId, e);
            return false;
        }
    }
    
    /**
     * 更新节点心跳
     */
    public boolean updateNodeHeartbeat(String nodeId) {
        try {
            logger.debug("Updating heartbeat for node: {}", nodeId);
            
            // 检查节点是否存在
            if (!nodeStatusMap.containsKey(nodeId)) {
                logger.warn("Received heartbeat from unregistered node: {}", nodeId);
                return false;
            }
            
            // 更新节点心跳时间
            NodeStatus status = nodeStatusMap.get(nodeId);
            status.updateHeartbeat();
            
            // 同步更新分布式执行管理器中的节点信息
            var distributedNode = executionManager.getRegisteredNodes().get(nodeId);
            if (distributedNode != null) {
                distributedNode.updateHeartbeat();
            }
            
            return true;
        } catch (Exception e) {
            logger.error("Failed to update heartbeat for node: {}", nodeId, e);
            return false;
        }
    }
    
    /**
     * 获取节点状态
     */
    public NodeStatus getNodeStatus(String nodeId) {
        return nodeStatusMap.get(nodeId);
    }
    
    /**
     * 获取所有节点状态
     */
    public Map<String, NodeStatus> getAllNodeStatuses() {
        // 过滤掉超时节点
        long currentTime = System.currentTimeMillis();
        return nodeStatusMap.entrySet().stream()
                .filter(entry -> currentTime - entry.getValue().getLastHeartbeat() < NODE_TIMEOUT_MS)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
    
    /**
     * 检查节点是否可用
     */
    public boolean isNodeAvailable(String nodeId) {
        NodeStatus status = nodeStatusMap.get(nodeId);
        if (status == null) {
            return false;
        }
        
        // 检查节点是否在超时时间内
        long currentTime = System.currentTimeMillis();
        return currentTime - status.getLastHeartbeat() < NODE_TIMEOUT_MS && status.isAvailable();
    }
    
    /**
     * 获取可用节点列表
     */
    public Set<String> getAvailableNodeIds() {
        long currentTime = System.currentTimeMillis();
        return nodeStatusMap.entrySet().stream()
                .filter(entry -> currentTime - entry.getValue().getLastHeartbeat() < NODE_TIMEOUT_MS)
                .filter(entry -> entry.getValue().isAvailable())
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }
    
    /**
     * 接收节点资源指标
     */
    public void receiveNodeResourceMetrics(String nodeId, String executionId, Map<String, Double> metrics) {
        try {
            logger.debug("Received node resource metrics from node: {}, execution: {}", nodeId, executionId);
            
            // 这里可以实现指标存储或处理逻辑
            // 例如保存到数据库或转发到其他服务进行实时监控
            
            // 更新节点状态中的最新指标
            NodeStatus status = nodeStatusMap.get(nodeId);
            if (status != null) {
                status.setLastMetricsTime(LocalDateTime.now());
                // 可以保存关键指标用于快速查看
                if (metrics.containsKey("cpuUsage")) {
                    status.setLastCpuUsage(metrics.get("cpuUsage"));
                }
                if (metrics.containsKey("memoryUsage")) {
                    status.setLastMemoryUsage(metrics.get("memoryUsage"));
                }
            }
            
        } catch (Exception e) {
            logger.error("Failed to process node resource metrics from node: {}", nodeId, e);
        }
    }
    
    /**
     * 接收JMeter进程指标
     */
    public void receiveJMeterProcessMetrics(String nodeId, String executionId, String jmeterProcessId, Map<String, Double> metrics) {
        try {
            logger.debug("Received JMeter process metrics from node: {}, execution: {}, process: {}", 
                    nodeId, executionId, jmeterProcessId);
            
            // 这里可以实现指标存储或处理逻辑
            // 例如保存到数据库或转发到其他服务进行实时监控
            
        } catch (Exception e) {
            logger.error("Failed to process JMeter process metrics from node: {}", nodeId, e);
        }
    }
    
    /**
     * 设置节点可用性
     */
    public void setNodeAvailability(String nodeId, boolean available) {
        NodeStatus status = nodeStatusMap.get(nodeId);
        if (status != null) {
            status.setAvailable(available);
            logger.info("Node {} availability set to: {}", nodeId, available);
        }
    }
    
    /**
     * 节点状态内部类
     */
    public static class NodeStatus {
        private String nodeId;
        private String address;
        private boolean available;
        private long lastHeartbeat;
        private LocalDateTime lastMetricsTime;
        private Double lastCpuUsage;
        private Double lastMemoryUsage;
        private int runningExecutions;
        
        public NodeStatus(String nodeId, String address) {
            this.nodeId = nodeId;
            this.address = address;
            this.available = true;
            this.lastHeartbeat = System.currentTimeMillis();
            this.lastMetricsTime = LocalDateTime.now();
            this.runningExecutions = 0;
        }
        
        // Getters and Setters
        public String getNodeId() { return nodeId; }
        public void setNodeId(String nodeId) { this.nodeId = nodeId; }
        
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        
        public boolean isAvailable() { return available; }
        public void setAvailable(boolean available) { this.available = available; }
        
        public long getLastHeartbeat() { return lastHeartbeat; }
        public void updateHeartbeat() { this.lastHeartbeat = System.currentTimeMillis(); }
        
        public LocalDateTime getLastMetricsTime() { return lastMetricsTime; }
        public void setLastMetricsTime(LocalDateTime lastMetricsTime) { this.lastMetricsTime = lastMetricsTime; }
        
        public Double getLastCpuUsage() { return lastCpuUsage; }
        public void setLastCpuUsage(Double lastCpuUsage) { this.lastCpuUsage = lastCpuUsage; }
        
        public Double getLastMemoryUsage() { return lastMemoryUsage; }
        public void setLastMemoryUsage(Double lastMemoryUsage) { this.lastMemoryUsage = lastMemoryUsage; }
        
        public int getRunningExecutions() { return runningExecutions; }
        public void setRunningExecutions(int runningExecutions) { this.runningExecutions = runningExecutions; }
        public void incrementRunningExecutions() { this.runningExecutions++; }
        public void decrementRunningExecutions() { 
            if (this.runningExecutions > 0) {
                this.runningExecutions--;
            }
        }
    }
}
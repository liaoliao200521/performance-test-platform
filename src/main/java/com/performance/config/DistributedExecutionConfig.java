package com.performance.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 分布式执行配置类
 * 用于配置分布式执行的相关参数
 */
@Component
@ConfigurationProperties(prefix = "performance.test.distributed")
public class DistributedExecutionConfig {
    
    /**
     * 是否启用分布式执行
     */
    private boolean enabled = false;
    
    /**
     * 默认负载生成器数量
     */
    private int defaultLoadGeneratorCount = 1;
    
    /**
     * 节点心跳超时时间（毫秒）
     */
    private long nodeHeartbeatTimeout = 30000;
    
    /**
     * 节点注册方式（static/service-discovery）
     */
    private String nodeRegistrationMode = "static";
    
    /**
     * 静态节点列表
     */
    private List<DistributedNode> staticNodes;
    
    // Getters and Setters
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public int getDefaultLoadGeneratorCount() {
        return defaultLoadGeneratorCount;
    }
    
    public void setDefaultLoadGeneratorCount(int defaultLoadGeneratorCount) {
        this.defaultLoadGeneratorCount = defaultLoadGeneratorCount;
    }
    
    public long getNodeHeartbeatTimeout() {
        return nodeHeartbeatTimeout;
    }
    
    public void setNodeHeartbeatTimeout(long nodeHeartbeatTimeout) {
        this.nodeHeartbeatTimeout = nodeHeartbeatTimeout;
    }
    
    public String getNodeRegistrationMode() {
        return nodeRegistrationMode;
    }
    
    public void setNodeRegistrationMode(String nodeRegistrationMode) {
        this.nodeRegistrationMode = nodeRegistrationMode;
    }
    
    public List<DistributedNode> getStaticNodes() {
        return staticNodes;
    }
    
    public void setStaticNodes(List<DistributedNode> staticNodes) {
        this.staticNodes = staticNodes;
    }
    
    /**
     * 分布式节点配置内部类
     */
    public static class DistributedNode {
        /**
         * 节点ID
         */
        private String id;
        
        /**
         * 节点地址
         */
        private String address;
        
        // Getters and Setters
        
        public String getId() {
            return id;
        }
        
        public void setId(String id) {
            this.id = id;
        }
        
        public String getAddress() {
            return address;
        }
        
        public void setAddress(String address) {
            this.address = address;
        }
    }
}
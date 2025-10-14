package com.performance.engine.manager;

import com.performance.config.DistributedExecutionConfig;
import com.performance.engine.ExecutionEngine;
import com.performance.engine.ExecutionException;
import com.performance.engine.config.ExecutionConfig;
import com.performance.engine.factory.ExecutionEngineFactory;
import com.performance.engine.impl.DistributedK6ExecutionEngine;
import com.performance.engine.impl.DistributedJMeterExecutionEngine;
import com.performance.model.LoadTestEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 分布式执行管理器
 * 负责管理分布式执行节点和协调分布式执行任务
 */
@Service
public class DistributedExecutionManager {
    
    private static final Logger logger = LoggerFactory.getLogger(DistributedExecutionManager.class);
    
    @Autowired
    private ExecutionEngineFactory engineFactory;
    
    @Autowired
    private DistributedExecutionConfig distributedExecutionConfig;
    
    // 分布式节点管理
    private final Map<String, DistributedNode> nodes = new ConcurrentHashMap<>();
    
    // 执行任务管理
    private final Map<String, DistributedExecutionTask> executionTasks = new ConcurrentHashMap<>();
    
    @PostConstruct
    public void initialize() {
        logger.info("Initializing DistributedExecutionManager");
        // 初始化分布式执行管理器
        initializeDistributedEngines();
        // 注册配置的静态节点
        registerStaticNodes();
    }
    
    /**
     * 初始化分布式引擎
     */
    private void initializeDistributedEngines() {
        try {
            // 检查是否存在支持分布式执行的引擎
            for (LoadTestEngine engineType : engineFactory.getSupportedEngines()) {
                ExecutionEngine engine = engineFactory.getEngine(engineType);
                // 识别所有类型的分布式引擎
                if (engine instanceof DistributedK6ExecutionEngine || engine instanceof DistributedJMeterExecutionEngine) {
                    logger.info("Found distributed execution engine: {}", engine.getEngineName());
                }
            }
        } catch (Exception e) {
            logger.error("Error initializing distributed engines", e);
        }
    }
    
    /**
     * 注册配置的静态节点
     */
    private void registerStaticNodes() {
        if (!distributedExecutionConfig.isEnabled()) {
            logger.info("Distributed execution is disabled, skipping static node registration");
            return;
        }
        
        if ("static".equals(distributedExecutionConfig.getNodeRegistrationMode())) {
            logger.info("Registering static nodes for distributed execution");
            for (DistributedExecutionConfig.DistributedNode nodeConfig : distributedExecutionConfig.getStaticNodes()) {
                registerNode(nodeConfig.getId(), nodeConfig.getAddress());
            }
        }
    }
    
    /**
     * 注册分布式节点
     */
    public void registerNode(String nodeId, String nodeAddress) {
        DistributedNode node = new DistributedNode(nodeId, nodeAddress);
        nodes.put(nodeId, node);
        logger.info("Registered distributed node: {} at {}", nodeId, nodeAddress);
    }
    
    /**
     * 注销分布式节点
     */
    public void unregisterNode(String nodeId) {
        nodes.remove(nodeId);
        logger.info("Unregistered distributed node: {}", nodeId);
    }
    
    /**
     * 获取所有注册的节点
     */
    public Map<String, DistributedNode> getRegisteredNodes() {
        return nodes;
    }
    
    /**
     * 检查节点是否可用
     */
    public boolean isNodeAvailable(String nodeId) {
        DistributedNode node = nodes.get(nodeId);
        return node != null && node.isAvailable();
    }
    
    /**
     * 启动分布式执行任务
     */
    public String startDistributedExecution(ExecutionConfig config) throws ExecutionException {
        logger.info("Starting distributed execution for task: {}", config.getTaskId());
        
        if (!distributedExecutionConfig.isEnabled()) {
            throw new ExecutionException("DISTRIBUTED_EXECUTION_DISABLED", "Distributed execution is disabled");
        }
        
        try {
            // 获取分布式执行引擎（根据配置选择）
            ExecutionEngine engine = getDistributedEngine(config);
            if (engine == null) {
                throw new ExecutionException("NO_DISTRIBUTED_ENGINE", "No distributed execution engine available");
            }
            
            // 如果配置中没有设置负载生成器数量，使用默认值
            if (config.getLoadGeneratorCount() <= 0) {
                config.setLoadGeneratorCount(distributedExecutionConfig.getDefaultLoadGeneratorCount());
            }
            
            // 准备执行环境
            engine.prepare(config);
            
            // 启动执行
            String executionId = engine.startExecution(config);
            
            // 记录执行任务
            DistributedExecutionTask task = new DistributedExecutionTask(executionId, config);
            executionTasks.put(executionId, task);
            
            logger.info("Distributed execution started successfully: {}", executionId);
            return executionId;
            
        } catch (Exception e) {
            logger.error("Failed to start distributed execution for task: {}", config.getTaskId(), e);
            throw new ExecutionException("DISTRIBUTED_EXECUTION_FAILED", 
                    "Failed to start distributed execution", e);
        }
    }
    
    /**
     * 停止分布式执行任务
     */
    public void stopDistributedExecution(String executionId) throws ExecutionException {
        logger.info("Stopping distributed execution: {}", executionId);
        
        try {
            DistributedExecutionTask task = executionTasks.get(executionId);
            if (task == null) {
                throw new ExecutionException("EXECUTION_NOT_FOUND", 
                        "Distributed execution not found: " + executionId, executionId);
            }
            
            // 获取执行引擎并停止执行
            ExecutionEngine engine = getDistributedEngine();
            if (engine != null) {
                engine.stopExecution(executionId);
            }
            
            // 清理执行任务
            executionTasks.remove(executionId);
            
            logger.info("Distributed execution stopped successfully: {}", executionId);
            
        } catch (Exception e) {
            logger.error("Failed to stop distributed execution: {}", executionId, e);
            throw new ExecutionException("DISTRIBUTED_EXECUTION_STOP_FAILED", 
                    "Failed to stop distributed execution", executionId, e);
        }
    }
    
    /**
     * 获取分布式执行引擎
     */
    private ExecutionEngine getDistributedEngine() {
        try {
            // 默认返回JMeter分布式引擎
            return engineFactory.getEngine(LoadTestEngine.JMETER);
        } catch (Exception e) {
            logger.warn("Failed to get distributed execution engine", e);
            return null;
        }
    }
    
    /**
     * 根据配置获取指定的分布式执行引擎
     */
    private ExecutionEngine getDistributedEngine(ExecutionConfig config) {
        try {
            if (config == null || config.getEngineType() == null) {
                logger.warn("No engine type specified in config, using default JMeter engine");
                return getDistributedEngine();
            }
            
            // 根据配置的引擎类型获取相应的分布式引擎
            ExecutionEngine engine = engineFactory.getEngine(config.getEngineType());
            logger.info("Using distributed execution engine: {}", engine.getEngineName());
            return engine;
        } catch (Exception e) {
            logger.warn("Failed to get specified distributed execution engine, using default", e);
            return getDistributedEngine();
        }
    }
    
    /**
     * 获取执行状态
     */
    public ExecutionEngine.ExecutionStatus getExecutionStatus(String executionId) throws ExecutionException {
        DistributedExecutionTask task = executionTasks.get(executionId);
        if (task == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Distributed execution not found: " + executionId, executionId);
        }
        
        ExecutionEngine engine = getDistributedEngine();
        if (engine == null) {
            throw new ExecutionException("NO_DISTRIBUTED_ENGINE", "No distributed execution engine available");
        }
        
        return engine.getExecutionStatus(executionId);
    }
    
    /**
     * 获取执行进度
     */
    public ExecutionEngine.ExecutionProgress getExecutionProgress(String executionId) throws ExecutionException {
        DistributedExecutionTask task = executionTasks.get(executionId);
        if (task == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Distributed execution not found: " + executionId, executionId);
        }
        
        ExecutionEngine engine = getDistributedEngine();
        if (engine == null) {
            throw new ExecutionException("NO_DISTRIBUTED_ENGINE", "No distributed execution engine available");
        }
        
        return engine.getExecutionProgress(executionId);
    }
    
    /**
     * 获取执行结果
     */
    public Object getExecutionResult(String executionId) throws ExecutionException {
        DistributedExecutionTask task = executionTasks.get(executionId);
        if (task == null) {
            throw new ExecutionException("EXECUTION_NOT_FOUND", 
                    "Distributed execution not found: " + executionId, executionId);
        }
        
        ExecutionEngine engine = getDistributedEngine();
        if (engine == null) {
            throw new ExecutionException("NO_DISTRIBUTED_ENGINE", "No distributed execution engine available");
        }
        
        return engine.getExecutionResult(executionId);
    }
    
    /**
     * 分布式节点内部类
     */
    public static class DistributedNode {
        private String nodeId;
        private String address;
        private boolean available;
        private long lastHeartbeat;
        
        public DistributedNode(String nodeId, String address) {
            this.nodeId = nodeId;
            this.address = address;
            this.available = true;
            this.lastHeartbeat = System.currentTimeMillis();
        }
        
        // Getters and Setters
        public String getNodeId() {
            return nodeId;
        }
        
        public void setNodeId(String nodeId) {
            this.nodeId = nodeId;
        }
        
        public String getAddress() {
            return address;
        }
        
        public void setAddress(String address) {
            this.address = address;
        }
        
        public boolean isAvailable() {
            return available;
        }
        
        public void setAvailable(boolean available) {
            this.available = available;
        }
        
        public long getLastHeartbeat() {
            return lastHeartbeat;
        }
        
        public void updateHeartbeat() {
            this.lastHeartbeat = System.currentTimeMillis();
        }
    }
    
    /**
     * 分布式执行任务内部类
     */
    public static class DistributedExecutionTask {
        private String executionId;
        private ExecutionConfig config;
        private long startTime;
        private String status;
        
        public DistributedExecutionTask(String executionId, ExecutionConfig config) {
            this.executionId = executionId;
            this.config = config;
            this.startTime = System.currentTimeMillis();
            this.status = "RUNNING";
        }
        
        // Getters and Setters
        public String getExecutionId() {
            return executionId;
        }
        
        public void setExecutionId(String executionId) {
            this.executionId = executionId;
        }
        
        public ExecutionConfig getConfig() {
            return config;
        }
        
        public void setConfig(ExecutionConfig config) {
            this.config = config;
        }
        
        public long getStartTime() {
            return startTime;
        }
        
        public void setStartTime(long startTime) {
            this.startTime = startTime;
        }
        
        public String getStatus() {
            return status;
        }
        
        public void setStatus(String status) {
            this.status = status;
        }
    }
}
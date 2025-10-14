package com.performance.engine.factory;

import com.performance.engine.ExecutionEngine;
import com.performance.engine.impl.GatlingExecutionEngine;
import com.performance.engine.impl.JMeterExecutionEngine;
import com.performance.engine.impl.K6ExecutionEngine;
import com.performance.model.LoadTestEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 执行引擎工厂类
 * 负责管理和提供各种压测引擎实例
 */
@Component
public class ExecutionEngineFactory implements ApplicationContextAware {
    
    private static final Logger logger = LoggerFactory.getLogger(ExecutionEngineFactory.class);
    
    private ApplicationContext applicationContext;
    
    // 引擎缓存：引擎类型 -> 引擎实例
    private final Map<LoadTestEngine, ExecutionEngine> engineCache = new ConcurrentHashMap<>();
    
    // 引擎可用性状态：引擎类型 -> 是否可用
    private final Map<LoadTestEngine, Boolean> engineAvailability = new ConcurrentHashMap<>();
    
    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
    
    @PostConstruct
    public void initialize() {
        logger.info("Initializing ExecutionEngineFactory");
        
        // 发现并注册引擎
        discoverAndRegisterEngines();
        
        // 检查引擎可用性
        checkEngineAvailability();
        
        logger.info("ExecutionEngineFactory initialized with {} engines", engineCache.size());
    }
    
    /**
     * 获取指定类型的执行引擎
     */
    public ExecutionEngine getEngine(LoadTestEngine engineType) {
        if (engineType == null) {
            throw new IllegalArgumentException("Engine type cannot be null");
        }
        
        ExecutionEngine engine = engineCache.get(engineType);
        if (engine == null) {
            throw new IllegalArgumentException("Unsupported engine type: " + engineType);
        }
        
        if (!isEngineAvailable(engineType)) {
            throw new IllegalStateException("Engine is not available: " + engineType);
        }
        
        return engine;
    }
    
    /**
     * 获取所有支持的引擎类型
     */
    public Set<LoadTestEngine> getSupportedEngines() {
        return new HashSet<>(engineCache.keySet());
    }
    
    /**
     * 获取所有可用的引擎类型
     */
    public Set<LoadTestEngine> getAvailableEngines() {
        Set<LoadTestEngine> availableEngines = new HashSet<>();
        
        for (Map.Entry<LoadTestEngine, Boolean> entry : engineAvailability.entrySet()) {
            // 临时禁用K6引擎
            if (entry.getKey() == LoadTestEngine.K6) {
                continue; // 跳过K6引擎
            }
            
            if (Boolean.TRUE.equals(entry.getValue())) {
                availableEngines.add(entry.getKey());
            }
        }
        
        return availableEngines;
    }
    
    /**
     * 检查指定引擎是否可用
     */
    public boolean isEngineAvailable(LoadTestEngine engineType) {
        // 临时禁用K6引擎
        if (engineType == LoadTestEngine.K6) {
            return false;
        }
        
        return Boolean.TRUE.equals(engineAvailability.get(engineType));
    }
    
    /**
     * 获取引擎信息
     */
    public EngineInfo getEngineInfo(LoadTestEngine engineType) {
        ExecutionEngine engine = engineCache.get(engineType);
        if (engine == null) {
            return null;
        }
        
        EngineInfo info = new EngineInfo();
        info.setEngineType(engineType);
        info.setEngineName(engine.getEngineName());
        info.setEngineVersion(engine.getEngineVersion());
        info.setAvailable(isEngineAvailable(engineType));
        
        return info;
    }
    
    /**
     * 获取所有引擎信息
     */
    public List<EngineInfo> getAllEngineInfo() {
        List<EngineInfo> engineInfoList = new ArrayList<>();
        
        for (LoadTestEngine engineType : engineCache.keySet()) {
            // 临时禁用K6引擎
            if (engineType == LoadTestEngine.K6) {
                continue; // 跳过K6引擎
            }
            
            EngineInfo info = getEngineInfo(engineType);
            if (info != null) {
                engineInfoList.add(info);
            }
        }
        
        // 按引擎类型排序
        engineInfoList.sort(Comparator.comparing(info -> info.getEngineType().name()));
        
        return engineInfoList;
    }
    
    /**
     * 刷新引擎可用性状态
     */
    public void refreshEngineAvailability() {
        logger.info("Refreshing engine availability");
        checkEngineAvailability();
    }
    
    /**
     * 创建新的引擎实例（用于特殊场景）
     */
    public ExecutionEngine createNewEngineInstance(LoadTestEngine engineType) {
        switch (engineType) {
            case JMETER:
                return new JMeterExecutionEngine();
            // 其他引擎类型的实例化可以在这里添加
            // case GATLING:
            //     return new GatlingExecutionEngine();
            // case K6:
            //     return new K6ExecutionEngine();
            default:
                throw new IllegalArgumentException("Unsupported engine type: " + engineType);
        }
    }
    
    /**
     * 获取推荐的引擎类型
     */
    public LoadTestEngine getRecommendedEngine(EngineSelectionCriteria criteria) {
        Set<LoadTestEngine> availableEngines = getAvailableEngines();
        
        if (availableEngines.isEmpty()) {
            throw new IllegalStateException("No available engines");
        }
        
        // 根据条件选择最适合的引擎
        if (criteria != null) {
            // 优先考虑用户偏好
            if (criteria.getPreferredEngine() != null && 
                availableEngines.contains(criteria.getPreferredEngine())) {
                return criteria.getPreferredEngine();
            }
            
            // 根据脚本类型选择
            if (criteria.getScriptType() != null) {
                LoadTestEngine engineByScript = selectEngineByScriptType(criteria.getScriptType());
                // 确保推荐的引擎不是K6
                if (engineByScript != null && engineByScript != LoadTestEngine.K6 && 
                    availableEngines.contains(engineByScript)) {
                    return engineByScript;
                }
            }
            
            // 根据负载特征选择
            if (criteria.getConcurrentUsers() > 10000) {
                // 高并发场景优先选择Gatling（跳过K6）
                if (availableEngines.contains(LoadTestEngine.GATLING)) {
                    return LoadTestEngine.GATLING;
                }
            }
            
            // 如果启用分布式执行，优先选择支持分布式执行的引擎（跳过K6）
            if (criteria.isDistributedExecution()) {
                // 在实际实现中，应该检查引擎是否支持分布式执行
                // 这里简化处理，优先选择Gatling引擎而不是K6
                if (availableEngines.contains(LoadTestEngine.GATLING)) {
                    return LoadTestEngine.GATLING;
                }
            }
        }
        
        // 默认优先级：JMeter > Gatling > 其他（排除K6）
        if (availableEngines.contains(LoadTestEngine.JMETER)) {
            return LoadTestEngine.JMETER;
        }
        if (availableEngines.contains(LoadTestEngine.GATLING)) {
            return LoadTestEngine.GATLING;
        }
        
        // 返回第一个可用的引擎（不包括K6）
        return availableEngines.iterator().next();
    }
    
    // 私有辅助方法
    
    private void discoverAndRegisterEngines() {
        logger.debug("Discovering execution engines from Spring context");
        
        // 从Spring上下文中获取所有ExecutionEngine的实现
        Map<String, ExecutionEngine> engines = applicationContext.getBeansOfType(ExecutionEngine.class);
        
        for (Map.Entry<String, ExecutionEngine> entry : engines.entrySet()) {
            ExecutionEngine engine = entry.getValue();
            LoadTestEngine engineType = engine.getEngineType();
            
            // 临时禁用K6引擎
            if (engineType == LoadTestEngine.K6) {
                logger.info("Temporarily disabled K6 engine as requested");
                continue;
            }
            
            logger.debug("Discovered engine: {} - {}", engineType, engine.getEngineName());
            engineCache.put(engineType, engine);
        }
        
        // 如果没有发现任何引擎，创建默认引擎
        if (engineCache.isEmpty()) {
            logger.warn("No engines discovered from Spring context, creating default engines");
            createDefaultEngines();
        }
    }
    
    private void createDefaultEngines() {
        // 创建默认的JMeter引擎
        try {
            JMeterExecutionEngine jmeterEngine = new JMeterExecutionEngine();
            engineCache.put(LoadTestEngine.JMETER, jmeterEngine);
            logger.info("Created default JMeter engine");
        } catch (Exception e) {
            logger.error("Failed to create default JMeter engine", e);
        }
        
        // 创建默认的Gatling引擎
        try {
            GatlingExecutionEngine gatlingEngine = new GatlingExecutionEngine();
            engineCache.put(LoadTestEngine.GATLING, gatlingEngine);
            logger.info("Created default Gatling engine");
        } catch (Exception e) {
            logger.error("Failed to create default Gatling engine", e);
        }
        
        // 临时禁用K6引擎：注释掉K6引擎的创建
        /*
        // 创建默认的K6引擎
        try {
            K6ExecutionEngine k6Engine = new K6ExecutionEngine();
            engineCache.put(LoadTestEngine.K6, k6Engine);
            logger.info("Created default K6 engine");
        } catch (Exception e) {
            logger.error("Failed to create default K6 engine", e);
        }
        */
    }
    
    private void checkEngineAvailability() {
        logger.debug("Checking engine availability");
        
        for (Map.Entry<LoadTestEngine, ExecutionEngine> entry : engineCache.entrySet()) {
            LoadTestEngine engineType = entry.getKey();
            ExecutionEngine engine = entry.getValue();
            
            try {
                boolean isAvailable = engine.isAvailable();
                engineAvailability.put(engineType, isAvailable);
                
                logger.info("Engine {} availability: {}", engineType, isAvailable);
                
                if (!isAvailable) {
                    logger.warn("Engine {} is not available: {}", 
                            engineType, engine.getEngineName());
                }
            } catch (Exception e) {
                logger.error("Error checking availability for engine: {}", engineType, e);
                engineAvailability.put(engineType, false);
            }
        }
    }
    
    private LoadTestEngine selectEngineByScriptType(String scriptType) {
        if (scriptType == null) {
            return null;
        }
        
        String lowerScriptType = scriptType.toLowerCase();
        
        if (lowerScriptType.contains("jmx")) {
            return LoadTestEngine.JMETER;
        } else if (lowerScriptType.contains("scala") || lowerScriptType.contains("gatling")) {
            return LoadTestEngine.GATLING;
        } else if (lowerScriptType.contains("js") || lowerScriptType.contains("javascript")) {
            // 临时禁用K6引擎：返回Gatling而不是K6
            // return LoadTestEngine.K6;
            return LoadTestEngine.GATLING;
        }
        
        return null;
    }
    
    /**
     * 引擎信息内部类
     */
    public static class EngineInfo {
        private LoadTestEngine engineType;
        private String engineName;
        private String engineVersion;
        private boolean available;
        
        // Getters and Setters
        public LoadTestEngine getEngineType() {
            return engineType;
        }
        
        public void setEngineType(LoadTestEngine engineType) {
            this.engineType = engineType;
        }
        
        public String getEngineName() {
            return engineName;
        }
        
        public void setEngineName(String engineName) {
            this.engineName = engineName;
        }
        
        public String getEngineVersion() {
            return engineVersion;
        }
        
        public void setEngineVersion(String engineVersion) {
            this.engineVersion = engineVersion;
        }
        
        public boolean isAvailable() {
            return available;
        }
        
        public void setAvailable(boolean available) {
            this.available = available;
        }
        
        @Override
        public String toString() {
            return "EngineInfo{" +
                    "engineType=" + engineType +
                    ", engineName='" + engineName + '\'' +
                    ", engineVersion='" + engineVersion + '\'' +
                    ", available=" + available +
                    '}';
        }
    }
    
    /**
     * 引擎选择条件内部类
     */
    public static class EngineSelectionCriteria {
        private LoadTestEngine preferredEngine;
        private String scriptType;
        private int concurrentUsers;
        private int durationMinutes;
        private boolean distributedExecution;
        
        // 构造函数
        public EngineSelectionCriteria() {}
        
        public EngineSelectionCriteria(LoadTestEngine preferredEngine, String scriptType, 
                                     int concurrentUsers, int durationMinutes, boolean distributedExecution) {
            this.preferredEngine = preferredEngine;
            this.scriptType = scriptType;
            this.concurrentUsers = concurrentUsers;
            this.durationMinutes = durationMinutes;
            this.distributedExecution = distributedExecution;
        }
        
        // Getters and Setters
        public LoadTestEngine getPreferredEngine() {
            return preferredEngine;
        }
        
        public void setPreferredEngine(LoadTestEngine preferredEngine) {
            this.preferredEngine = preferredEngine;
        }
        
        public String getScriptType() {
            return scriptType;
        }
        
        public void setScriptType(String scriptType) {
            this.scriptType = scriptType;
        }
        
        public int getConcurrentUsers() {
            return concurrentUsers;
        }
        
        public void setConcurrentUsers(int concurrentUsers) {
            this.concurrentUsers = concurrentUsers;
        }
        
        public int getDurationMinutes() {
            return durationMinutes;
        }
        
        public void setDurationMinutes(int durationMinutes) {
            this.durationMinutes = durationMinutes;
        }
        
        public boolean isDistributedExecution() {
            return distributedExecution;
        }
        
        public void setDistributedExecution(boolean distributedExecution) {
            this.distributedExecution = distributedExecution;
        }
        
        @Override
        public String toString() {
            return "EngineSelectionCriteria{" +
                    "preferredEngine=" + preferredEngine +
                    ", scriptType='" + scriptType + '\'' +
                    ", concurrentUsers=" + concurrentUsers +
                    ", durationMinutes=" + durationMinutes +
                    ", distributedExecution=" + distributedExecution +
                    '}';
        }
    }
}
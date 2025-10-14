package com.performance.service;

import com.performance.model.MonitorConfig;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 监控配置服务接口
 */
public interface MonitorConfigService {
    
    /**
     * 创建监控配置
     */
    MonitorConfig createMonitorConfig(MonitorConfig monitorConfig);
    
    /**
     * 更新监控配置
     */
    MonitorConfig updateMonitorConfig(Long id, MonitorConfig monitorConfig);
    
    /**
     * 根据ID查找监控配置
     */
    Optional<MonitorConfig> findById(Long id);
    
    /**
     * 根据配置名称查找
     */
    Optional<MonitorConfig> findByConfigName(String configName);
    
    /**
     * 分页查询所有配置
     */
    Page<MonitorConfig> findAll(Pageable pageable);
    
    /**
     * 根据监控类型查找配置
     */
    List<MonitorConfig> findByMonitorType(MonitorConfig.MonitorType monitorType);
    
    /**
     * 查找已启用的配置
     */
    List<MonitorConfig> findEnabledConfigs();
    
    /**
     * 启用/禁用配置
     */
    void updateConfigStatus(Long id, Boolean enabled);
    
    /**
     * 删除配置
     */
    void deleteById(Long id);
    
    /**
     * 验证配置
     */
    ValidationResult validateConfig(MonitorConfig config);
    
    /**
     * 复制配置
     */
    MonitorConfig copyConfig(Long id, String newName);
    
    /**
     * 数据清理
     */
    void cleanupExpiredConfigs(LocalDateTime cutoffTime);
    
    /**
     * 验证结果类
     */
    class ValidationResult {
        private boolean valid = true;
        private List<String> errors = new java.util.ArrayList<>();
        private List<String> warnings = new java.util.ArrayList<>();
        
        public boolean isValid() { return valid && errors.isEmpty(); }
        public void setValid(boolean valid) { this.valid = valid; }
        
        public List<String> getErrors() { return errors; }
        public void addError(String error) { this.errors.add(error); this.valid = false; }
        
        public List<String> getWarnings() { return warnings; }
        public void addWarning(String warning) { this.warnings.add(warning); }
    }
}
package com.performance.service.impl;

import com.performance.model.MonitorConfig;
import com.performance.repository.MonitorConfigRepository;
import com.performance.service.MonitorConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 监控配置服务实现类
 */
@Service
@Transactional
public class MonitorConfigServiceImpl implements MonitorConfigService {
    
    private static final Logger logger = LoggerFactory.getLogger(MonitorConfigServiceImpl.class);
    
    @Autowired
    public MonitorConfigRepository monitorConfigRepository;
    
    @Override
    public MonitorConfig createMonitorConfig(MonitorConfig monitorConfig) {
        logger.info("Creating monitor config: {}", monitorConfig.getConfigName());
        validateConfig(monitorConfig);
        return monitorConfigRepository.save(monitorConfig);
    }
    
    @Override
    public MonitorConfig updateMonitorConfig(Long id, MonitorConfig monitorConfig) {
        logger.info("Updating monitor config: {}", id);
        
        Optional<MonitorConfig> existingConfig = monitorConfigRepository.findById(id);
        if (!existingConfig.isPresent()) {
            throw new RuntimeException("Monitor config not found: " + id);
        }
        
        MonitorConfig configToUpdate = existingConfig.get();
        configToUpdate.setConfigName(monitorConfig.getConfigName());
        configToUpdate.setDescription(monitorConfig.getDescription());
        configToUpdate.setMonitorType(monitorConfig.getMonitorType());
        configToUpdate.setCollectionInterval(monitorConfig.getCollectionInterval());
        configToUpdate.setEnabled(monitorConfig.getEnabled());
        configToUpdate.setRetentionDays(monitorConfig.getRetentionDays());
        configToUpdate.setTargets(monitorConfig.getTargets());
        configToUpdate.setThresholds(monitorConfig.getThresholds());
        configToUpdate.setAlertRules(monitorConfig.getAlertRules());
        configToUpdate.setUpdatedAt(LocalDateTime.now());
        
        validateConfig(configToUpdate);
        return monitorConfigRepository.save(configToUpdate);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<MonitorConfig> findById(Long id) {
        return monitorConfigRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<MonitorConfig> findByConfigName(String configName) {
        return monitorConfigRepository.findByConfigName(configName);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<MonitorConfig> findAll(Pageable pageable) {
        return monitorConfigRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MonitorConfig> findByMonitorType(MonitorConfig.MonitorType monitorType) {
        return monitorConfigRepository.findByMonitorType(monitorType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<MonitorConfig> findEnabledConfigs() {
        return monitorConfigRepository.findByEnabled(true);
    }
    
    @Override
    public void updateConfigStatus(Long id, Boolean enabled) {
        logger.info("Updating monitor config status: {} to {}", id, enabled);
        monitorConfigRepository.updateEnabledStatus(id, enabled, LocalDateTime.now());
    }
    
    @Override
    public void deleteById(Long id) {
        logger.info("Deleting monitor config: {}", id);
        monitorConfigRepository.deleteById(id);
    }
    
    @Override
    public ValidationResult validateConfig(MonitorConfig config) {
        ValidationResult result = new ValidationResult();
        
        // 验证配置名称
        if (!StringUtils.hasText(config.getConfigName())) {
            result.addError("配置名称不能为空");
        }
        
        // 验证监控类型
        if (config.getMonitorType() == null) {
            result.addError("监控类型不能为空");
        }
        
        // 验证采集间隔
        if (config.getCollectionInterval() == null || config.getCollectionInterval() <= 0) {
            result.addError("采集间隔必须大于0秒");
        }
        
        // 验证数据保留天数
        if (config.getRetentionDays() == null || config.getRetentionDays() <= 0) {
            result.addError("数据保留天数必须大于0");
        }
        
        return result;
    }
    
    @Override
    public MonitorConfig copyConfig(Long id, String newName) {
        logger.info("Copying monitor config: {} to {}", id, newName);
        
        Optional<MonitorConfig> existingConfig = monitorConfigRepository.findById(id);
        if (!existingConfig.isPresent()) {
            throw new RuntimeException("Monitor config not found: " + id);
        }
        
        MonitorConfig originalConfig = existingConfig.get();
        MonitorConfig copiedConfig = new MonitorConfig();
        copiedConfig.setConfigName(newName);
        copiedConfig.setDescription(originalConfig.getDescription());
        copiedConfig.setMonitorType(originalConfig.getMonitorType());
        copiedConfig.setCollectionInterval(originalConfig.getCollectionInterval());
        copiedConfig.setEnabled(originalConfig.getEnabled());
        copiedConfig.setRetentionDays(originalConfig.getRetentionDays());
        copiedConfig.setTargets(originalConfig.getTargets());
        copiedConfig.setThresholds(originalConfig.getThresholds());
        copiedConfig.setAlertRules(originalConfig.getAlertRules());
        copiedConfig.setCreatedBy(originalConfig.getCreatedBy());
        
        validateConfig(copiedConfig);
        return monitorConfigRepository.save(copiedConfig);
    }
    
    @Override
    public void cleanupExpiredConfigs(LocalDateTime cutoffTime) {
        logger.info("Cleaning up monitor configs before: {}", cutoffTime);
        monitorConfigRepository.deleteByCreatedAtBefore(cutoffTime);
    }
}
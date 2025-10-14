package com.performance.service.impl;

import com.performance.model.MonitorConfig;
import com.performance.model.MonitorRule;
import com.performance.repository.MonitorConfigRepository;
import com.performance.repository.MonitorRuleRepository;
import com.performance.service.MonitoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 监控服务实现类
 * 提供监控配置和监控规则的业务功能实现
 */
@Service
public class MonitoringServiceImpl implements MonitoringService {
    
    @Autowired
    private MonitorConfigRepository monitorConfigRepository;
    
    @Autowired
    private MonitorRuleRepository monitorRuleRepository;
    
    @Override
    public MonitorConfig createMonitorConfig(MonitorConfig monitorConfig) {
        return monitorConfigRepository.save(monitorConfig);
    }
    
    @Override
    public MonitorConfig updateMonitorConfig(MonitorConfig monitorConfig) {
        return monitorConfigRepository.save(monitorConfig);
    }
    
    @Override
    public MonitorConfig getMonitorConfigById(Long id) {
        Optional<MonitorConfig> monitorConfig = monitorConfigRepository.findById(id);
        return monitorConfig.orElse(null);
    }
    
    @Override
    public List<MonitorConfig> getAllMonitorConfigs() {
        return monitorConfigRepository.findAll();
    }
    
    @Override
    public void deleteMonitorConfig(Long id) {
        monitorConfigRepository.deleteById(id);
    }
    
    @Override
    public MonitorRule createMonitorRule(MonitorRule monitorRule) {
        return monitorRuleRepository.save(monitorRule);
    }
    
    @Override
    public MonitorRule updateMonitorRule(MonitorRule monitorRule) {
        return monitorRuleRepository.save(monitorRule);
    }
    
    @Override
    public MonitorRule getMonitorRuleById(Long id) {
        Optional<MonitorRule> monitorRule = monitorRuleRepository.findById(id);
        return monitorRule.orElse(null);
    }
    
    @Override
    public List<MonitorRule> getMonitorRulesByConfigId(Long configId) {
        return monitorRuleRepository.findByMonitorConfigId(configId);
    }
    
    @Override
    public void deleteMonitorRule(Long id) {
        monitorRuleRepository.deleteById(id);
    }
    
    @Override
    public void enableMonitorConfig(Long configId) {
        MonitorConfig config = getMonitorConfigById(configId);
        if (config != null) {
            config.setEnabled(true);
            monitorConfigRepository.save(config);
        }
    }
    
    @Override
    public void disableMonitorConfig(Long configId) {
        MonitorConfig config = getMonitorConfigById(configId);
        if (config != null) {
            config.setEnabled(false);
            monitorConfigRepository.save(config);
        }
    }
    
    @Override
    public MonitorConfig createMonitorConfigForTestPlan(Long testPlanId, MonitorConfig monitorConfig) {
        // 为测试计划创建监控配置
        // 这里可以添加特定于测试计划的监控配置逻辑
        monitorConfig.setCreatedBy("System-TestPlan-" + testPlanId);
        return monitorConfigRepository.save(monitorConfig);
    }
}
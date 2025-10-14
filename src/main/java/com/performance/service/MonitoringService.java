package com.performance.service;

import com.performance.model.MonitorConfig;
import com.performance.model.MonitorRule;

import java.util.List;

/**
 * 监控服务接口
 * 提供监控配置和监控规则的业务功能
 */
public interface MonitoringService {
    
    /**
     * 创建监控配置
     */
    MonitorConfig createMonitorConfig(MonitorConfig monitorConfig);
    
    /**
     * 更新监控配置
     */
    MonitorConfig updateMonitorConfig(MonitorConfig monitorConfig);
    
    /**
     * 根据ID获取监控配置
     */
    MonitorConfig getMonitorConfigById(Long id);
    
    /**
     * 获取所有监控配置
     */
    List<MonitorConfig> getAllMonitorConfigs();
    
    /**
     * 删除监控配置
     */
    void deleteMonitorConfig(Long id);
    
    /**
     * 创建监控规则
     */
    MonitorRule createMonitorRule(MonitorRule monitorRule);
    
    /**
     * 更新监控规则
     */
    MonitorRule updateMonitorRule(MonitorRule monitorRule);
    
    /**
     * 根据ID获取监控规则
     */
    MonitorRule getMonitorRuleById(Long id);
    
    /**
     * 根据监控配置ID获取监控规则列表
     */
    List<MonitorRule> getMonitorRulesByConfigId(Long configId);
    
    /**
     * 删除监控规则
     */
    void deleteMonitorRule(Long id);
    
    /**
     * 启用监控配置
     */
    void enableMonitorConfig(Long configId);
    
    /**
     * 禁用监控配置
     */
    void disableMonitorConfig(Long configId);
    
    /**
     * 为测试计划创建监控配置
     */
    MonitorConfig createMonitorConfigForTestPlan(Long testPlanId, MonitorConfig monitorConfig);
}
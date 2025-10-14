package com.performance.service;

import com.performance.dto.TestPlanDTO;
import com.performance.model.TestPlan;
import com.performance.model.TestResult;
import java.util.List;
import java.util.Map;

/**
 * 测试服务接口
 */
public interface TestService {
    
    /**
     * 创建测试计划
     */
    TestPlan createTestPlan(TestPlan testPlan);
    
    /**
     * 获取所有测试计划
     */
    List<TestPlan> getAllTestPlans();
    
    /**
     * 根据ID获取测试计划
     */
    TestPlan getTestPlanById(Long id);
    
    /**
     * 更新测试计划
     */
    TestPlan updateTestPlan(TestPlan testPlan);
    
    /**
     * 删除测试计划
     */
    void deleteTestPlan(Long id);
    
    /**
     * 启动测试
     */
    Map<String, Object> startTest(Long id);
    
    /**
     * 停止测试
     */
    Map<String, Object> stopTest(Long id);
    
    /**
     * 获取测试结果
     */
    List<TestResult> getTestResults(Long id);
    
    /**
     * 获取测试摘要
     */
    Map<String, Object> getTestSummary(Long id);
    
    /**
     * 获取系统状态
     */
    Map<String, Object> getSystemStatus();
    
    /**
     * 根据测试场景ID获取测试计划
     */
    List<TestPlan> getTestPlansByScenarioId(Long scenarioId);
    
    /**
     * 根据场景配置ID获取测试计划
     */
    List<TestPlan> getTestPlansByScenarioConfigId(Long scenarioConfigId);
}
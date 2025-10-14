package com.performance.service;

import com.performance.model.TestCaseInstance;
import java.util.List;

/**
 * 测试用例实例服务接口
 */
public interface TestCaseInstanceService {
    
    /**
     * 创建测试用例实例
     */
    TestCaseInstance createTestCaseInstance(TestCaseInstance testCaseInstance);
    
    /**
     * 获取所有测试用例实例
     */
    List<TestCaseInstance> getAllTestCaseInstances();
    
    /**
     * 根据ID获取测试用例实例
     */
    TestCaseInstance getTestCaseInstanceById(Long id);
    
    /**
     * 更新测试用例实例
     */
    TestCaseInstance updateTestCaseInstance(TestCaseInstance testCaseInstance);
    
    /**
     * 删除测试用例实例
     */
    void deleteTestCaseInstance(Long id);
    
    /**
     * 根据测试用例ID获取实例列表
     */
    List<TestCaseInstance> getTestCaseInstancesByTestCaseId(Long testCaseId);
    
    /**
     * 根据测试计划ID获取实例列表
     */
    List<TestCaseInstance> getTestCaseInstancesByTestPlanId(Long testPlanId);
    
    /**
     * 根据状态获取实例列表
     */
    List<TestCaseInstance> getTestCaseInstancesByStatus(String status);
    
    /**
     * 根据测试结果获取实例列表
     */
    List<TestCaseInstance> getTestCaseInstancesByResult(String result);
    
    /**
     * 搜索测试用例实例
     */
    List<TestCaseInstance> searchTestCaseInstances(String keyword);
    
    /**
     * 开始执行测试
     */
    TestCaseInstance startTest(Long id);
    
    /**
     * 完成测试
     */
    TestCaseInstance completeTest(Long id, String result, String resultDetails);
    
    /**
     * 测试失败
     */
    TestCaseInstance failTest(Long id, String errorMessage, String stackTrace);
    
    /**
     * 跳过测试
     */
    TestCaseInstance skipTest(Long id, String reason);
    
    /**
     * 重试测试
     */
    TestCaseInstance retryTest(Long id);
}






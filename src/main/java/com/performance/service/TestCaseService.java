package com.performance.service;

import com.performance.model.TestCase;
import com.performance.model.TestCaseResult;
import java.util.List;
import java.util.Map;

/**
 * 测试用例服务接口
 */
public interface TestCaseService {
    
    /**
     * 创建测试用例
     */
    TestCase createTestCase(TestCase testCase);
    
    /**
     * 获取所有测试用例
     */
    List<TestCase> getAllTestCases();
    
    /**
     * 根据ID获取测试用例
     */
    TestCase getTestCaseById(Long id);
    
    /**
     * 根据测试计划ID获取测试用例
     */
    List<TestCase> getTestCasesByTestPlanId(Long testPlanId);
    
    /**
     * 根据分类获取测试用例
     */
    List<TestCase> getTestCasesByCategory(String category);
    
    /**
     * 根据标签获取测试用例
     */
    List<TestCase> getTestCasesByTag(String tag);
    
    /**
     * 更新测试用例
     */
    TestCase updateTestCase(TestCase testCase);
    
    /**
     * 删除测试用例
     */
    void deleteTestCase(Long id);
    
    /**
     * 启用/禁用测试用例
     */
    TestCase toggleTestCaseStatus(Long id);
    
    /**
     * 执行单个测试用例
     */
    TestCaseResult executeTestCase(Long id);
    
    /**
     * 批量执行测试用例
     */
    List<TestCaseResult> executeTestCases(List<Long> ids);
    
    /**
     * 获取测试用例执行结果
     */
    List<TestCaseResult> getTestCaseResults(Long testCaseId);
    
    /**
     * 获取测试用例统计信息
     */
    Map<String, Object> getTestCaseStatistics(Long testCaseId);
    
    /**
     * 导入测试用例（支持多种格式）
     */
    List<TestCase> importTestCases(String content, String format);
    
    /**
     * 导出测试用例
     */
    String exportTestCases(List<Long> ids, String format);
    
    /**
     * 复制测试用例
     */
    TestCase copyTestCase(Long id, String newName);
    
    /**
     * 移动测试用例到其他测试计划
     */
    TestCase moveTestCase(Long id, Long targetTestPlanId);
}






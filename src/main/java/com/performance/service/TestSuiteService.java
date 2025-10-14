package com.performance.service;

import com.performance.model.TestSuite;
import java.util.List;

/**
 * 测试用例集服务接口
 */
public interface TestSuiteService {
    
    /**
     * 创建测试用例集
     */
    TestSuite createTestSuite(TestSuite testSuite);
    
    /**
     * 获取所有测试用例集
     */
    List<TestSuite> getAllTestSuites();
    
    /**
     * 根据ID获取测试用例集
     */
    TestSuite getTestSuiteById(Long id);
    
    /**
     * 更新测试用例集
     */
    TestSuite updateTestSuite(TestSuite testSuite);
    
    /**
     * 删除测试用例集
     */
    void deleteTestSuite(Long id);
    
    /**
     * 根据项目ID获取测试用例集
     */
    List<TestSuite> getTestSuitesByProjectId(Long projectId);
    
    /**
     * 根据负责人获取测试用例集
     */
    List<TestSuite> getTestSuitesByOwner(String owner);
    
    /**
     * 根据分类获取测试用例集
     */
    List<TestSuite> getTestSuitesByCategory(String category);
    
    /**
     * 搜索测试用例集
     */
    List<TestSuite> searchTestSuites(String keyword);
    
    /**
     * 启用/禁用测试用例集
     */
    TestSuite toggleTestSuiteStatus(Long id, boolean enabled);
}






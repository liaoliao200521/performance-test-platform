package com.performance.service;

import com.performance.model.TestScenario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 测试场景服务接口
 * 提供测试场景的业务逻辑处理
 */
public interface TestScenarioService {
    
    /**
     * 创建测试场景
     */
    TestScenario createTestScenario(TestScenario testScenario);
    
    /**
     * 根据ID获取测试场景
     */
    Optional<TestScenario> getTestScenarioById(Long id);
    
    /**
     * 获取所有测试场景
     */
    List<TestScenario> getAllTestScenarios();
    
    /**
     * 分页获取测试场景
     */
    Page<TestScenario> getTestScenarios(Pageable pageable);
    
    /**
     * 更新测试场景
     */
    TestScenario updateTestScenario(Long id, TestScenario testScenario);
    
    /**
     * 删除测试场景
     */
    void deleteTestScenario(Long id);
    
    /**
     * 根据场景名称查找测试场景
     */
    List<TestScenario> getTestScenariosByName(String name);
    
    /**
     * 根据项目ID查找测试场景
     */
    List<TestScenario> getTestScenariosByProjectId(Long projectId);
    
    /**
     * 根据项目ID分页查找测试场景
     */
    Page<TestScenario> getTestScenariosByProjectId(Long projectId, Pageable pageable);
    
    /**
     * 根据分类查找测试场景
     */
    List<TestScenario> getTestScenariosByCategory(String category);
    
    /**
     * 根据风险等级查找测试场景
     */
    List<TestScenario> getTestScenariosByRiskLevel(String riskLevel);
    
    /**
     * 根据优先级查找测试场景
     */
    List<TestScenario> getTestScenariosByPriority(Integer priority);
    
    /**
     * 获取启用的测试场景
     */
    List<TestScenario> getEnabledTestScenarios();
    
    /**
     * 根据多个条件查询测试场景
     */
    Page<TestScenario> searchTestScenarios(Long projectId, String category, 
                                         String riskLevel, Boolean enabled, Pageable pageable);
    
    /**
     * 复制测试场景
     */
    TestScenario copyTestScenario(Long id, String newName, String creator);
    
    /**
     * 获取测试场景统计信息
     */
    Object getTestScenarioStatistics(Long projectId);
}
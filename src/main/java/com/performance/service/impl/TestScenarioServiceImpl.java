package com.performance.service.impl;

import com.performance.model.TestScenario;
import com.performance.model.Project;
import com.performance.repository.TestScenarioRepository;
import com.performance.repository.ProjectRepository;
import com.performance.service.TestScenarioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * 测试场景服务实现类
 * 提供测试场景的业务逻辑处理
 */
@Service
@Transactional
public class TestScenarioServiceImpl implements TestScenarioService {
    
    private static final Logger logger = LoggerFactory.getLogger(TestScenarioServiceImpl.class);
    
    @Autowired
    private TestScenarioRepository testScenarioRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    /**
     * 创建测试场景
     */
    @Override
    public TestScenario createTestScenario(TestScenario testScenario) {
        logger.info("Creating test scenario: {}", testScenario.getName());
        
        // 设置默认值
        setDefaultValues(testScenario);
        
        // 验证测试场景
        validateTestScenario(testScenario);
        
        // 如果传入了projectId但没有设置project对象，则根据projectId查找并设置project对象
        if (testScenario.getProject() == null && testScenario.getProjectId() != null) {
            Optional<Project> projectOpt = projectRepository.findById(testScenario.getProjectId());
            if (projectOpt.isPresent()) {
                testScenario.setProject(projectOpt.get());
            }
        }
        
        // 保存测试场景
        TestScenario savedScenario = testScenarioRepository.save(testScenario);
        logger.info("Test scenario created successfully with ID: {}", savedScenario.getId());
        
        return savedScenario;
    }
    
    /**
     * 根据ID获取测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<TestScenario> getTestScenarioById(Long id) {
        logger.debug("Fetching test scenario by ID: {}", id);
        return testScenarioRepository.findById(id);
    }
    
    /**
     * 获取所有测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public List<TestScenario> getAllTestScenarios() {
        logger.debug("Fetching all test scenarios");
        return testScenarioRepository.findAll();
    }
    
    /**
     * 分页获取测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public Page<TestScenario> getTestScenarios(Pageable pageable) {
        logger.debug("Fetching test scenarios with pagination");
        return testScenarioRepository.findAll(pageable);
    }
    
    /**
     * 更新测试场景
     */
    @Override
    public TestScenario updateTestScenario(Long id, TestScenario testScenario) {
        logger.info("Updating test scenario with ID: {}", id);
        
        // 验证测试场景存在
        Optional<TestScenario> existingOpt = testScenarioRepository.findById(id);
        if (!existingOpt.isPresent()) {
            throw new IllegalArgumentException("测试场景不存在: " + id);
        }
        
        TestScenario existing = existingOpt.get();
        
        // 更新字段
        existing.setName(testScenario.getName());
        existing.setDescription(testScenario.getDescription());
        existing.setCategory(testScenario.getCategory());
        existing.setBusinessFlow(testScenario.getBusinessFlow());
        existing.setPreconditions(testScenario.getPreconditions());
        existing.setTestSteps(testScenario.getTestSteps());
        existing.setExpectedResults(testScenario.getExpectedResults());
        existing.setRiskLevel(testScenario.getRiskLevel());
        existing.setPriority(testScenario.getPriority());
        existing.setEnabled(testScenario.getEnabled());
        existing.setProject(testScenario.getProject());
        
        // 验证测试场景
        validateTestScenario(existing);
        
        // 保存更新
        TestScenario updatedScenario = testScenarioRepository.save(existing);
        logger.info("Test scenario updated successfully with ID: {}", updatedScenario.getId());
        
        return updatedScenario;
    }
    
    /**
     * 删除测试场景
     */
    @Override
    public void deleteTestScenario(Long id) {
        logger.info("Deleting test scenario with ID: {}", id);
        
        // 验证测试场景存在
        if (!testScenarioRepository.existsById(id)) {
            throw new IllegalArgumentException("测试场景不存在: " + id);
        }
        
        // 删除测试场景
        testScenarioRepository.deleteById(id);
        logger.info("Test scenario deleted successfully with ID: {}", id);
    }
    
    /**
     * 根据场景名称查找测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public List<TestScenario> getTestScenariosByName(String name) {
        logger.debug("Fetching test scenarios by name: {}", name);
        return testScenarioRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * 根据项目ID查找测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public List<TestScenario> getTestScenariosByProjectId(Long projectId) {
        logger.debug("Fetching test scenarios by project ID: {}", projectId);
        return testScenarioRepository.findByProjectId(projectId);
    }
    
    /**
     * 根据项目ID分页查找测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public Page<TestScenario> getTestScenariosByProjectId(Long projectId, Pageable pageable) {
        logger.debug("Fetching test scenarios by project ID: {} with pagination", projectId);
        return testScenarioRepository.findByProjectId(projectId, pageable);
    }
    
    /**
     * 根据分类查找测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public List<TestScenario> getTestScenariosByCategory(String category) {
        logger.debug("Fetching test scenarios by category: {}", category);
        return testScenarioRepository.findByCategory(category);
    }
    
    /**
     * 根据风险等级查找测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public List<TestScenario> getTestScenariosByRiskLevel(String riskLevel) {
        logger.debug("Fetching test scenarios by risk level: {}", riskLevel);
        return testScenarioRepository.findByRiskLevel(riskLevel);
    }
    
    /**
     * 根据优先级查找测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public List<TestScenario> getTestScenariosByPriority(Integer priority) {
        logger.debug("Fetching test scenarios by priority: {}", priority);
        return testScenarioRepository.findByPriority(priority);
    }
    
    /**
     * 获取启用的测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public List<TestScenario> getEnabledTestScenarios() {
        logger.debug("Fetching enabled test scenarios");
        return testScenarioRepository.findByEnabled(true);
    }
    
    /**
     * 根据多个条件查询测试场景
     */
    @Override
    @Transactional(readOnly = true)
    public Page<TestScenario> searchTestScenarios(Long projectId, String category, 
                                               String riskLevel, Boolean enabled, Pageable pageable) {
        logger.debug("Searching test scenarios with conditions - projectId: {}, category: {}, riskLevel: {}, enabled: {}", 
                    projectId, category, riskLevel, enabled);
        return testScenarioRepository.findByMultipleConditions(projectId, category, riskLevel, enabled, pageable);
    }
    
    /**
     * 复制测试场景
     */
    @Override
    public TestScenario copyTestScenario(Long id, String newName, String creator) {
        logger.info("Copying test scenario with ID: {}", id);
        
        // 验证测试场景存在
        Optional<TestScenario> originalOpt = testScenarioRepository.findById(id);
        if (!originalOpt.isPresent()) {
            throw new IllegalArgumentException("测试场景不存在: " + id);
        }
        
        TestScenario original = originalOpt.get();
        TestScenario copy = createCopyOfScenario(original, newName, creator);
        
        // 保存复制的测试场景
        TestScenario savedCopy = testScenarioRepository.save(copy);
        logger.info("Test scenario copied successfully with ID: {}", savedCopy.getId());
        
        return savedCopy;
    }
    
    /**
     * 获取测试场景统计信息
     */
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getTestScenarioStatistics(Long projectId) {
        logger.debug("Fetching test scenario statistics for project ID: {}", projectId);
        
        // 获取测试场景总数
        long totalScenarios = testScenarioRepository.count();
        
        // 获取启用的测试场景数
        long enabledScenarios = testScenarioRepository.countByEnabledTrue();
        
        // 获取按分类统计的数据
        List<Object[]> categoryStats = testScenarioRepository.countByCategoryGrouped();
        
        // 获取按风险等级统计的数据
        List<Object[]> riskLevelStats = testScenarioRepository.countByRiskLevelGrouped();
        
        // 构造返回结果
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalScenarios", totalScenarios);
        stats.put("enabledScenarios", enabledScenarios);
        stats.put("categoryStats", categoryStats);
        stats.put("riskLevelStats", riskLevelStats);
        
        return stats;
    }
    
    // 私有辅助方法
    
    /**
     * 设置默认值
     */
    private void setDefaultValues(TestScenario scenario) {
        if (scenario.getPriority() == null) {
            scenario.setPriority(1);
        }
        if (scenario.getEnabled() == null) {
            scenario.setEnabled(true);
        }
    }
    
    /**
     * 验证测试场景
     */
    private void validateTestScenario(TestScenario scenario) {
        if (scenario.getName() == null || scenario.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("场景名称不能为空");
        }
        
        if (scenario.getPriority() != null && (scenario.getPriority() < 1 || scenario.getPriority() > 5)) {
            throw new IllegalArgumentException("优先级必须在1-5之间");
        }
    }
    
    /**
     * 创建测试场景副本
     */
    private TestScenario createCopyOfScenario(TestScenario original, String newName, String creator) {
        TestScenario copy = new TestScenario();
        
        // 基本信息
        copy.setName(newName);
        copy.setDescription(original.getDescription());
        copy.setCategory(original.getCategory());
        copy.setBusinessFlow(original.getBusinessFlow());
        copy.setPreconditions(original.getPreconditions());
        copy.setTestSteps(original.getTestSteps());
        copy.setExpectedResults(original.getExpectedResults());
        copy.setRiskLevel(original.getRiskLevel());
        copy.setPriority(original.getPriority());
        copy.setEnabled(original.getEnabled());
        copy.setProject(original.getProject());
        
        return copy;
    }
}
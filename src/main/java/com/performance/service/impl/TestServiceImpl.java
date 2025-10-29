package com.performance.service.impl;

import com.performance.model.Project;
import com.performance.model.ScenarioConfig;
import com.performance.model.TestPlan;
import com.performance.model.TestResult;
import com.performance.model.TestScenario;
import com.performance.repository.ProjectRepository;
import com.performance.repository.ScenarioConfigRepository;
import com.performance.repository.TestPlanRepository;
import com.performance.repository.TestScenarioRepository;
import com.performance.service.TestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 测试服务实现类
 */
@Service
public class TestServiceImpl implements TestService {
    
    @Autowired
    private TestPlanRepository testPlanRepository;
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Autowired
    private TestScenarioRepository testScenarioRepository;
    
    @Autowired
    private ScenarioConfigRepository scenarioConfigRepository;
    
    private final Map<Long, List<TestResult>> testResults = new ConcurrentHashMap<>();
    
    @Override
    public TestPlan createTestPlan(TestPlan testPlan) {
        // 设置关联的项目
        if (testPlan.getProject() != null && testPlan.getProject().getId() != null) {
            projectRepository.findById(testPlan.getProject().getId()).ifPresent(testPlan::setProject);
        }
        
        // 设置关联的测试场景
        if (testPlan.getScenario() != null && testPlan.getScenario().getId() != null) {
            testScenarioRepository.findById(testPlan.getScenario().getId()).ifPresent(testPlan::setScenario);
        }
        
        // 设置关联的场景配置
        if (testPlan.getScenarioConfig() != null && testPlan.getScenarioConfig().getId() != null) {
            scenarioConfigRepository.findById(testPlan.getScenarioConfig().getId()).ifPresent(testPlan::setScenarioConfig);
        }
        
        return testPlanRepository.save(testPlan);
    }
    
    @Override
    public List<TestPlan> getAllTestPlans() {
        return testPlanRepository.findAll();
    }
    
    @Override
    public TestPlan getTestPlanById(Long id) {
        Optional<TestPlan> testPlan = testPlanRepository.findById(id);
        return testPlan.orElse(null);
    }
    
    @Override
    public TestPlan updateTestPlan(TestPlan testPlan) {
        if (testPlan.getId() != null && testPlanRepository.existsById(testPlan.getId())) {
            return testPlanRepository.save(testPlan);
        }
        throw new IllegalArgumentException("测试计划不存在");
    }
    
    @Override
    public void deleteTestPlan(Long id) {
        testPlanRepository.deleteById(id);
        testResults.remove(id);
    }
    
    @Override
    public Map<String, Object> startTest(Long id) {
        TestPlan testPlan = getTestPlanById(id);
        if (testPlan == null) {
            throw new IllegalArgumentException("测试计划不存在");
        }
        
        testPlan.setStatus(TestPlan.TestStatus.RUNNING);
        testPlanRepository.save(testPlan);
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "测试已启动");
        result.put("testPlanId", id);
        result.put("status", "RUNNING");
        
        // 这里应该启动实际的性能测试
        // 暂时只是模拟启动
        
        return result;
    }
    
    @Override
    public Map<String, Object> stopTest(Long id) {
        TestPlan testPlan = getTestPlanById(id);
        if (testPlan == null) {
            throw new IllegalArgumentException("测试计划不存在");
        }
        
        testPlan.setStatus(TestPlan.TestStatus.STOPPED);
        testPlanRepository.save(testPlan);
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "测试已停止");
        result.put("testPlanId", id);
        result.put("status", "STOPPED");
        
        return result;
    }
    
    @Override
    public List<TestResult> getTestResults(Long id) {
        return testResults.getOrDefault(id, new ArrayList<>());
    }
    
    @Override
    public Map<String, Object> getTestSummary(Long id) {
        TestPlan testPlan = getTestPlanById(id);
        if (testPlan == null) {
            throw new IllegalArgumentException("测试计划不存在");
        }
        
        List<TestResult> results = getTestResults(id);
        Map<String, Object> summary = new HashMap<>();
        summary.put("testPlanId", id);
        summary.put("testPlanName", testPlan.getName());
        summary.put("status", testPlan.getStatus());
        summary.put("totalRequests", results.size());
        
        if (!results.isEmpty()) {
            double avgResponseTime = results.stream()
                .mapToInt(TestResult::getResponseTime)
                .average()
                .orElse(0.0);
            summary.put("averageResponseTime", avgResponseTime);
            
            int maxResponseTime = results.stream()
                .mapToInt(TestResult::getResponseTime)
                .max()
                .orElse(0);
            summary.put("maxResponseTime", maxResponseTime);
            
            int minResponseTime = results.stream()
                .mapToInt(TestResult::getResponseTime)
                .min()
                .orElse(0);
            summary.put("minResponseTime", minResponseTime);
        }
        
        return summary;
    }
    
    @Override
    public Map<String, Object> getSystemStatus() {
        List<TestPlan> allTestPlans = getAllTestPlans();
        Map<String, Object> status = new HashMap<>();
        status.put("totalTestPlans", allTestPlans.size());
        status.put("runningTests", allTestPlans.stream()
            .filter(p -> p.getStatus() == TestPlan.TestStatus.RUNNING)
            .count());
        status.put("completedTests", allTestPlans.stream()
            .filter(p -> p.getStatus() == TestPlan.TestStatus.COMPLETED)
            .count());
        status.put("systemStatus", "RUNNING");
        status.put("timestamp", System.currentTimeMillis());
        
        return status;
    }
    
    @Override
    public List<TestPlan> getTestPlansByScenarioId(Long scenarioId) {
        return testPlanRepository.findByScenarioId(scenarioId);
    }
    
    @Override
    public List<TestPlan> getTestPlansByScenarioConfigId(Long scenarioConfigId) {
        return testPlanRepository.findByScenarioConfigId(scenarioConfigId);
    }
}
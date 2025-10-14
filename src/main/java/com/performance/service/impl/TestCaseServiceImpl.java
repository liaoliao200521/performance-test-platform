package com.performance.service.impl;

import com.performance.model.TestCase;
import com.performance.model.TestCaseResult;
import com.performance.service.TestCaseService;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 测试用例服务实现类
 */
@Service
public class TestCaseServiceImpl implements TestCaseService {
    
    private final Map<Long, TestCase> testCases = new ConcurrentHashMap<>();
    private final Map<Long, List<TestCaseResult>> testCaseResults = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    @Override
    public TestCase createTestCase(TestCase testCase) {
        testCase.setId(idGenerator.getAndIncrement());
        testCases.put(testCase.getId(), testCase);
        return testCase;
    }
    
    @Override
    public List<TestCase> getAllTestCases() {
        return new ArrayList<>(testCases.values());
    }
    
    @Override
    public TestCase getTestCaseById(Long id) {
        return testCases.get(id);
    }
    
    @Override
    public List<TestCase> getTestCasesByTestPlanId(Long testPlanId) {
        return testCases.values().stream()
            .filter(tc -> tc.getTestPlan() != null && tc.getTestPlan().getId().equals(testPlanId))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<TestCase> getTestCasesByCategory(String category) {
        return testCases.values().stream()
            .filter(tc -> category.equals(tc.getCategory()))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<TestCase> getTestCasesByTag(String tag) {
        return testCases.values().stream()
            .filter(tc -> tc.getTags() != null && tc.getTags().contains(tag))
            .collect(Collectors.toList());
    }
    
    @Override
    public TestCase updateTestCase(TestCase testCase) {
        if (testCase.getId() != null && testCases.containsKey(testCase.getId())) {
            testCases.put(testCase.getId(), testCase);
            return testCase;
        }
        throw new IllegalArgumentException("测试用例不存在");
    }
    
    @Override
    public void deleteTestCase(Long id) {
        testCases.remove(id);
        testCaseResults.remove(id);
    }
    
    @Override
    public TestCase toggleTestCaseStatus(Long id) {
        TestCase testCase = getTestCaseById(id);
        if (testCase == null) {
            throw new IllegalArgumentException("测试用例不存在");
        }
        
        testCase.setEnabled(!testCase.getEnabled());
        testCases.put(id, testCase);
        return testCase;
    }
    
    @Override
    public TestCaseResult executeTestCase(Long id) {
        TestCase testCase = getTestCaseById(id);
        if (testCase == null) {
            throw new IllegalArgumentException("测试用例不存在");
        }
        
        if (!testCase.getEnabled()) {
            throw new IllegalStateException("测试用例已禁用");
        }
        
        // 创建测试结果
        TestCaseResult result = new TestCaseResult();
        result.setTestCase(testCase);
        result.setTestPlan(testCase.getTestPlan());
        result.setRequestUrl(testCase.getTargetUrl());
        result.setHttpMethod(testCase.getHttpMethod());
        result.setRequestHeaders(testCase.getRequestHeaders());
        result.setRequestBody(testCase.getRequestBody());
        result.setTimestamp(System.currentTimeMillis());
        result.setStatus(TestCaseResult.TestResultStatus.RUNNING);
        
        // 这里应该执行实际的HTTP请求
        // 暂时模拟执行结果
        try {
            // 模拟HTTP请求
            result.setResponseTime(100 + new Random().nextInt(1000));
            result.setStatusCode(200);
            result.setResponseBody("模拟响应内容");
            result.setResponseHeaders("Content-Type: application/json");
            
            // 执行断言
            boolean assertionPassed = executeAssertions(testCase, result);
            result.setAssertionPassed(assertionPassed);
            result.setStatus(assertionPassed ? 
                TestCaseResult.TestResultStatus.PASSED : 
                TestCaseResult.TestResultStatus.FAILED);
            
            if (!assertionPassed) {
                result.setAssertionMessage("状态码断言失败");
            }
            
        } catch (Exception e) {
            result.setStatus(TestCaseResult.TestResultStatus.ERROR);
            result.setErrorMessage(e.getMessage());
        }
        
        // 保存结果
        testCaseResults.computeIfAbsent(id, k -> new ArrayList<>()).add(result);
        
        return result;
    }
    
    @Override
    public List<TestCaseResult> executeTestCases(List<Long> ids) {
        List<TestCaseResult> results = new ArrayList<>();
        for (Long id : ids) {
            try {
                results.add(executeTestCase(id));
            } catch (Exception e) {
                // 记录错误但继续执行其他测试用例
                TestCaseResult errorResult = new TestCaseResult();
                errorResult.setTestCase(getTestCaseById(id));
                errorResult.setStatus(TestCaseResult.TestResultStatus.ERROR);
                errorResult.setErrorMessage(e.getMessage());
                errorResult.setTimestamp(System.currentTimeMillis());
                results.add(errorResult);
            }
        }
        return results;
    }
    
    @Override
    public List<TestCaseResult> getTestCaseResults(Long testCaseId) {
        return testCaseResults.getOrDefault(testCaseId, new ArrayList<>());
    }
    
    @Override
    public Map<String, Object> getTestCaseStatistics(Long testCaseId) {
        List<TestCaseResult> results = getTestCaseResults(testCaseId);
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalExecutions", results.size());
        stats.put("passed", results.stream()
            .filter(r -> r.getStatus() == TestCaseResult.TestResultStatus.PASSED)
            .count());
        stats.put("failed", results.stream()
            .filter(r -> r.getStatus() == TestCaseResult.TestResultStatus.FAILED)
            .count());
        stats.put("error", results.stream()
            .filter(r -> r.getStatus() == TestCaseResult.TestResultStatus.ERROR)
            .count());
        
        if (!results.isEmpty()) {
            double avgResponseTime = results.stream()
                .mapToInt(TestCaseResult::getResponseTime)
                .average()
                .orElse(0.0);
            stats.put("averageResponseTime", avgResponseTime);
            
            int maxResponseTime = results.stream()
                .mapToInt(TestCaseResult::getResponseTime)
                .max()
                .orElse(0);
            stats.put("maxResponseTime", maxResponseTime);
            
            int minResponseTime = results.stream()
                .mapToInt(TestCaseResult::getResponseTime)
                .min()
                .orElse(0);
            stats.put("minResponseTime", minResponseTime);
        }
        
        return stats;
    }
    
    @Override
    public List<TestCase> importTestCases(String content, String format) {
        // 这里应该实现不同格式的导入逻辑
        // 暂时返回空列表
        return new ArrayList<>();
    }
    
    @Override
    public String exportTestCases(List<Long> ids, String format) {
        // 这里应该实现不同格式的导出逻辑
        // 暂时返回空字符串
        return "";
    }
    
    @Override
    public TestCase copyTestCase(Long id, String newName) {
        TestCase original = getTestCaseById(id);
        if (original == null) {
            throw new IllegalArgumentException("测试用例不存在");
        }
        
        TestCase copy = new TestCase();
        copy.setName(newName);
        copy.setDescription(original.getDescription() + " (副本)");
        copy.setTargetUrl(original.getTargetUrl());
        copy.setHttpMethod(original.getHttpMethod());
        copy.setRequestHeaders(original.getRequestHeaders());
        copy.setRequestBody(original.getRequestBody());
        copy.setExpectedResponse(original.getExpectedResponse());
        copy.setExpectedStatusCode(original.getExpectedStatusCode());
        copy.setTimeout(original.getTimeout());
        copy.setRetryCount(original.getRetryCount());
        copy.setCategory(original.getCategory());
        copy.setTags(original.getTags());
        copy.setPriority(original.getPriority());
        copy.setTestPlan(original.getTestPlan());
        
        return createTestCase(copy);
    }
    
    @Override
    public TestCase moveTestCase(Long id, Long targetTestPlanId) {
        TestCase testCase = getTestCaseById(id);
        if (testCase == null) {
            throw new IllegalArgumentException("测试用例不存在");
        }
        
        // 这里应该验证目标测试计划是否存在
        // 暂时直接设置
        testCase.setTestPlan(null); // 清除原关联
        testCases.put(id, testCase);
        
        return testCase;
    }
    
    /**
     * 执行断言验证
     */
    private boolean executeAssertions(TestCase testCase, TestCaseResult result) {
        // 检查状态码
        if (testCase.getExpectedStatusCode() != null && 
            !testCase.getExpectedStatusCode().equals(result.getStatusCode())) {
            return false;
        }
        
        // 这里可以添加更多断言逻辑
        // 比如检查响应内容、响应头等
        
        return true;
    }
}






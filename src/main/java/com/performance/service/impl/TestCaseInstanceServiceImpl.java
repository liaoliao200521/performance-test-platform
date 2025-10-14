package com.performance.service.impl;

import com.performance.model.TestCaseInstance;
import com.performance.service.TestCaseInstanceService;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 测试用例实例服务实现类
 */
@Service
public class TestCaseInstanceServiceImpl implements TestCaseInstanceService {
    
    private final Map<Long, TestCaseInstance> testCaseInstances = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    @Override
    public TestCaseInstance createTestCaseInstance(TestCaseInstance testCaseInstance) {
        testCaseInstance.setId(idGenerator.getAndIncrement());
        testCaseInstances.put(testCaseInstance.getId(), testCaseInstance);
        return testCaseInstance;
    }
    
    @Override
    public List<TestCaseInstance> getAllTestCaseInstances() {
        return new ArrayList<>(testCaseInstances.values());
    }
    
    @Override
    public TestCaseInstance getTestCaseInstanceById(Long id) {
        return testCaseInstances.get(id);
    }
    
    @Override
    public TestCaseInstance updateTestCaseInstance(TestCaseInstance testCaseInstance) {
        if (testCaseInstance.getId() != null && testCaseInstances.containsKey(testCaseInstance.getId())) {
            testCaseInstances.put(testCaseInstance.getId(), testCaseInstance);
            return testCaseInstance;
        }
        throw new IllegalArgumentException("测试用例实例不存在或ID无效");
    }
    
    @Override
    public void deleteTestCaseInstance(Long id) {
        if (testCaseInstances.containsKey(id)) {
            testCaseInstances.remove(id);
        } else {
            throw new IllegalArgumentException("测试用例实例不存在");
        }
    }
    
    @Override
    public List<TestCaseInstance> getTestCaseInstancesByTestCaseId(Long testCaseId) {
        return testCaseInstances.values().stream()
                .filter(instance -> instance.getTestCase() != null && 
                        testCaseId.equals(instance.getTestCase().getId()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TestCaseInstance> getTestCaseInstancesByTestPlanId(Long testPlanId) {
        return testCaseInstances.values().stream()
                .filter(instance -> instance.getTestPlan() != null && 
                        testPlanId.equals(instance.getTestPlan().getId()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TestCaseInstance> getTestCaseInstancesByStatus(String status) {
        return testCaseInstances.values().stream()
                .filter(instance -> status.equals(instance.getStatus().name()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TestCaseInstance> getTestCaseInstancesByResult(String result) {
        return testCaseInstances.values().stream()
                .filter(instance -> result.equals(instance.getResult()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TestCaseInstance> searchTestCaseInstances(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTestCaseInstances();
        }
        
        String lowerKeyword = keyword.toLowerCase();
        return testCaseInstances.values().stream()
                .filter(instance -> 
                    (instance.getName() != null && instance.getName().toLowerCase().contains(lowerKeyword)) ||
                    (instance.getDescription() != null && instance.getDescription().toLowerCase().contains(lowerKeyword)) ||
                    (instance.getResult() != null && instance.getResult().toLowerCase().contains(lowerKeyword))
                )
                .collect(Collectors.toList());
    }
    
    @Override
    public TestCaseInstance startTest(Long id) {
        TestCaseInstance instance = getTestCaseInstanceById(id);
        if (instance != null) {
            instance.startTest();
            testCaseInstances.put(id, instance);
            return instance;
        }
        throw new IllegalArgumentException("测试用例实例不存在");
    }
    
    @Override
    public TestCaseInstance completeTest(Long id, String result, String resultDetails) {
        TestCaseInstance instance = getTestCaseInstanceById(id);
        if (instance != null) {
            instance.endTest(result, resultDetails);
            testCaseInstances.put(id, instance);
            return instance;
        }
        throw new IllegalArgumentException("测试用例实例不存在");
    }
    
    @Override
    public TestCaseInstance failTest(Long id, String errorMessage, String stackTrace) {
        TestCaseInstance instance = getTestCaseInstanceById(id);
        if (instance != null) {
            instance.failTest(errorMessage, stackTrace);
            testCaseInstances.put(id, instance);
            return instance;
        }
        throw new IllegalArgumentException("测试用例实例不存在");
    }
    
    @Override
    public TestCaseInstance skipTest(Long id, String reason) {
        TestCaseInstance instance = getTestCaseInstanceById(id);
        if (instance != null) {
            instance.skipTest(reason);
            testCaseInstances.put(id, instance);
            return instance;
        }
        throw new IllegalArgumentException("测试用例实例不存在");
    }
    
    @Override
    public TestCaseInstance retryTest(Long id) {
        TestCaseInstance instance = getTestCaseInstanceById(id);
        if (instance != null) {
            instance.setRetryCount(instance.getRetryCount() + 1);
            instance.setStatus(TestCaseInstance.TestInstanceStatus.PENDING);
            instance.setStartTime(null);
            instance.setEndTime(null);
            instance.setResult(null);
            instance.setResultDetails(null);
            instance.setErrorMessage(null);
            instance.setStackTrace(null);
            testCaseInstances.put(id, instance);
            return instance;
        }
        throw new IllegalArgumentException("测试用例实例不存在");
    }
}






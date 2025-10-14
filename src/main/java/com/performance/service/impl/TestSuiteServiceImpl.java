package com.performance.service.impl;

import com.performance.model.TestSuite;
import com.performance.service.TestSuiteService;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 测试用例集服务实现类
 */
@Service
public class TestSuiteServiceImpl implements TestSuiteService {
    
    private final Map<Long, TestSuite> testSuites = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    @Override
    public TestSuite createTestSuite(TestSuite testSuite) {
        testSuite.setId(idGenerator.getAndIncrement());
        testSuites.put(testSuite.getId(), testSuite);
        return testSuite;
    }
    
    @Override
    public List<TestSuite> getAllTestSuites() {
        return new ArrayList<>(testSuites.values());
    }
    
    @Override
    public TestSuite getTestSuiteById(Long id) {
        return testSuites.get(id);
    }
    
    @Override
    public TestSuite updateTestSuite(TestSuite testSuite) {
        if (testSuite.getId() != null && testSuites.containsKey(testSuite.getId())) {
            testSuites.put(testSuite.getId(), testSuite);
            return testSuite;
        }
        throw new IllegalArgumentException("测试用例集不存在或ID无效");
    }
    
    @Override
    public void deleteTestSuite(Long id) {
        if (testSuites.containsKey(id)) {
            testSuites.remove(id);
        } else {
            throw new IllegalArgumentException("测试用例集不存在");
        }
    }
    
    @Override
    public List<TestSuite> getTestSuitesByProjectId(Long projectId) {
        return testSuites.values().stream()
                .filter(testSuite -> testSuite.getProject() != null && 
                        projectId.equals(testSuite.getProject().getId()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TestSuite> getTestSuitesByOwner(String owner) {
        return testSuites.values().stream()
                .filter(testSuite -> owner.equals(testSuite.getOwner()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TestSuite> getTestSuitesByCategory(String category) {
        return testSuites.values().stream()
                .filter(testSuite -> category.equals(testSuite.getService()))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<TestSuite> searchTestSuites(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTestSuites();
        }
        
        String lowerKeyword = keyword.toLowerCase();
        return testSuites.values().stream()
                .filter(testSuite -> 
                    (testSuite.getName() != null && testSuite.getName().toLowerCase().contains(lowerKeyword)) ||
                    (testSuite.getDescription() != null && testSuite.getDescription().toLowerCase().contains(lowerKeyword)) ||
                    (testSuite.getTags() != null && testSuite.getTags().toLowerCase().contains(lowerKeyword))
                )
                .collect(Collectors.toList());
    }
    
    @Override
    public TestSuite toggleTestSuiteStatus(Long id, boolean enabled) {
        TestSuite testSuite = getTestSuiteById(id);
        if (testSuite != null) {
            testSuite.setEnabled(enabled);
            testSuites.put(id, testSuite);
            return testSuite;
        }
        throw new IllegalArgumentException("测试用例集不存在");
    }
}

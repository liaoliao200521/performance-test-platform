package com.performance.service.impl;

import com.performance.model.TestExecutionResult;
import com.performance.repository.TestExecutionResultRepository;
import com.performance.service.TestExecutionResultService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 测试执行结果服务实现类
 */
@Service
@Transactional
public class TestExecutionResultServiceImpl implements TestExecutionResultService {
    
    private static final Logger logger = LoggerFactory.getLogger(TestExecutionResultServiceImpl.class);
    
    @Autowired
    private TestExecutionResultRepository testExecutionResultRepository;
    
    @Override
    public TestExecutionResult saveResult(TestExecutionResult result) {
        logger.debug("Saving test execution result: {}", result);
        validateResult(result);
        return testExecutionResultRepository.save(result);
    }
    
    @Override
    public List<TestExecutionResult> saveResults(List<TestExecutionResult> results) {
        logger.debug("Saving {} test execution results", results.size());
        results.forEach(this::validateResult);
        return testExecutionResultRepository.saveAll(results);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TestExecutionResult> findById(Long id) {
        return testExecutionResultRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TestExecutionResult> findByExecutionId(String executionId) {
        return testExecutionResultRepository.findByExecutionId(executionId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestExecutionResult> findByTestScenario(String testScenario) {
        return testExecutionResultRepository.findByTestScenario(testScenario);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestExecutionResult> findByTestScenario(String testScenario, Pageable pageable) {
        return testExecutionResultRepository.findByTestScenario(testScenario, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestExecutionResult> findByExecutionStatus(TestExecutionResult.ExecutionStatus executionStatus) {
        return testExecutionResultRepository.findByExecutionStatus(executionStatus);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestExecutionResult> findByExecutionStatus(TestExecutionResult.ExecutionStatus executionStatus, Pageable pageable) {
        return testExecutionResultRepository.findByExecutionStatus(executionStatus, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestExecutionResult> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return testExecutionResultRepository.findByStartTimeBetween(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestExecutionResult> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        return testExecutionResultRepository.findByStartTimeBetween(startTime, endTime, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestExecutionResult> findRunningExecutions() {
        return testExecutionResultRepository.findRunningExecutions();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestExecutionResult> findCompletedExecutions() {
        return testExecutionResultRepository.findCompletedExecutions();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestExecutionResult> findFailedExecutions() {
        return testExecutionResultRepository.findFailedExecutions();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestExecutionResult> findLatestExecutions(Pageable pageable) {
        return testExecutionResultRepository.findLatestExecutions(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TestExecutionResult> findLatestByTestScenario(String testScenario) {
        return testExecutionResultRepository.findLatestByTestScenario(testScenario);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestExecutionResult> findBestPerformanceByResponseTime(Pageable pageable) {
        return testExecutionResultRepository.findBestPerformanceByResponseTime(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestExecutionResult> findBestPerformanceByTps(Pageable pageable) {
        return testExecutionResultRepository.findBestPerformanceByTps(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestExecutionResult> findBestPerformanceByErrorRate(Pageable pageable) {
        return testExecutionResultRepository.findBestPerformanceByErrorRate(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestExecutionResult> getPerformanceTrendByScenario(String testScenario, 
                                                                  LocalDateTime startTime, 
                                                                  LocalDateTime endTime) {
        return testExecutionResultRepository.findPerformanceTrendByScenario(testScenario, startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public PerformanceSummary getPerformanceSummary(LocalDateTime startTime, LocalDateTime endTime) {
        Object[] summaryData = testExecutionResultRepository.getPerformanceSummary(startTime, endTime);
        
        if (summaryData == null || summaryData.length == 0) {
            return new PerformanceSummary();
        }
        
        return new PerformanceSummary(
                (Double) summaryData[0], // avgResponseTime
                (Double) summaryData[1], // avgTps
                (Double) summaryData[2], // avgErrorRate
                (Double) summaryData[3], // minResponseTime
                (Double) summaryData[4], // maxResponseTime
                (Double) summaryData[5], // minTps
                (Double) summaryData[6], // maxTps
                (Long) summaryData[7]    // executionCount
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseTimeDistribution getResponseTimeDistribution() {
        Object[] distributionData = testExecutionResultRepository.getResponseTimeDistribution();
        
        if (distributionData == null || distributionData.length == 0) {
            return new ResponseTimeDistribution();
        }
        
        return new ResponseTimeDistribution(
                ((Number) distributionData[0]).longValue(), // excellent
                ((Number) distributionData[1]).longValue(), // good
                ((Number) distributionData[2]).longValue(), // fair
                ((Number) distributionData[3]).longValue(), // poor
                ((Number) distributionData[4]).longValue()  // bad
        );
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestExecutionResult> getPerformanceComparisonData(String testScenario, 
                                                                 List<String> executionIds) {
        // 这里可以根据需要实现更复杂的比较逻辑
        return testExecutionResultRepository.findByTestScenario(testScenario);
    }
    
    @Override
    public void updateExecutionStatus(String executionId, 
                                     TestExecutionResult.ExecutionStatus status, 
                                     String notes) {
        logger.info("Updating execution status for {}: {} - {}", executionId, status, notes);
        
        Optional<TestExecutionResult> resultOpt = testExecutionResultRepository.findByExecutionId(executionId);
        if (resultOpt.isPresent()) {
            TestExecutionResult result = resultOpt.get();
            result.setExecutionStatus(status);
            if (notes != null && !notes.trim().isEmpty()) {
                result.setExecutionNotes(notes);
            }
            if (TestExecutionResult.ExecutionStatus.COMPLETED.equals(status) ||
                TestExecutionResult.ExecutionStatus.FAILED.equals(status) ||
                TestExecutionResult.ExecutionStatus.CANCELLED.equals(status)) {
                result.setEndTime(LocalDateTime.now());
            }
            testExecutionResultRepository.save(result);
        } else {
            throw new RuntimeException("Execution result not found: " + executionId);
        }
    }
    
    @Override
    public void updatePerformanceMetrics(String executionId,
                                        Long totalRequests,
                                        Long successfulRequests,
                                        Long failedRequests,
                                        Double avgResponseTime,
                                        Double avgTps) {
        logger.debug("Updating performance metrics for execution: {}", executionId);
        
        Optional<TestExecutionResult> resultOpt = testExecutionResultRepository.findByExecutionId(executionId);
        if (resultOpt.isPresent()) {
            TestExecutionResult result = resultOpt.get();
            result.setTotalRequests(totalRequests);
            result.setSuccessfulRequests(successfulRequests);
            result.setFailedRequests(failedRequests);
            result.setAvgResponseTime(avgResponseTime);
            result.setAvgTps(avgTps);
            
            // 计算错误率
            if (totalRequests != null && totalRequests > 0) {
                double errorRate = (failedRequests != null ? failedRequests : 0) * 100.0 / totalRequests;
                result.setErrorRate(errorRate);
            }
            
            testExecutionResultRepository.save(result);
        } else {
            throw new RuntimeException("Execution result not found: " + executionId);
        }
    }
    
    @Override
    public void completeExecution(String executionId) {
        logger.info("Completing execution: {}", executionId);
        updateExecutionStatus(executionId, TestExecutionResult.ExecutionStatus.COMPLETED, null);
    }
    
    @Override
    public void failExecution(String executionId, String reason) {
        logger.info("Failing execution: {} - {}", executionId, reason);
        updateExecutionStatus(executionId, TestExecutionResult.ExecutionStatus.FAILED, reason);
    }
    
    @Override
    public void cancelExecution(String executionId) {
        logger.info("Cancelling execution: {}", executionId);
        updateExecutionStatus(executionId, TestExecutionResult.ExecutionStatus.CANCELLED, null);
    }
    
    @Override
    public void deleteById(Long id) {
        logger.info("Deleting test execution result by ID: {}", id);
        testExecutionResultRepository.deleteById(id);
    }
    
    @Override
    public void deleteByExecutionId(String executionId) {
        logger.info("Deleting test execution result by execution ID: {}", executionId);
        Optional<TestExecutionResult> result = testExecutionResultRepository.findByExecutionId(executionId);
        if (result.isPresent()) {
            testExecutionResultRepository.deleteById(result.get().getId());
        }
    }
    
    @Override
    public void cleanupExpiredData(LocalDateTime cutoffTime) {
        logger.info("Cleaning up expired test execution results before: {}", cutoffTime);
        testExecutionResultRepository.deleteByStartTimeBefore(cutoffTime);
    }
    
    @Override
    public Page<TestExecutionResult> searchResults(TestExecutionSearchCriteria criteria, Pageable pageable) {
        logger.debug("Searching test execution results with criteria: {}", criteria);
        
        return testExecutionResultRepository.findByMultipleConditions(
                criteria.getTestScenario(),
                criteria.getExecutionStatus(),
                criteria.getTestEnvironment(),
                criteria.getExecutionEngine(),
                criteria.getStartTime(),
                criteria.getEndTime(),
                criteria.getMinResponseTime(),
                criteria.getMaxResponseTime(),
                criteria.getMinTps(),
                criteria.getMaxTps(),
                pageable
        );
    }
    
    // 私有方法
    
    private void validateResult(TestExecutionResult result) {
        if (result.getExecutionId() == null || result.getExecutionId().trim().isEmpty()) {
            throw new IllegalArgumentException("执行ID不能为空");
        }
        if (result.getTestScenario() == null || result.getTestScenario().trim().isEmpty()) {
            throw new IllegalArgumentException("测试场景不能为空");
        }
    }
}
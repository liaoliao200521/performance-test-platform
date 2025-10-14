package com.performance.service;

import com.performance.model.MonitorConfig;
import com.performance.model.PerformanceMetric;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MetricCollectionService的单元测试
 */
@ExtendWith(MockitoExtension.class)
class MetricCollectionServiceTest {

    @Mock
    private PerformanceMetricService performanceMetricService;

    @Mock
    private MonitorConfigService monitorConfigService;

    @Mock
    private AlertService alertService;

    @InjectMocks
    private MetricCollectionService metricCollectionService;

    private String testExecutionId;
    private Map<String, Double> testMetrics;

    @BeforeEach
    void setUp() {
        testExecutionId = "test_execution_123";
        testMetrics = new HashMap<>();
        testMetrics.put("response_time", 150.0);
        testMetrics.put("throughput", 100.0);
        testMetrics.put("error_rate", 2.5);
    }

    @Test
    void testStartMonitoring() {
        // When
        metricCollectionService.startMonitoring(testExecutionId);

        // Then
        // 验证执行ID被添加到活跃执行集合中
        // 由于activeExecutions是私有字段，我们通过后续的收集操作来验证
        Map<String, Double> metrics = Collections.singletonMap("test_metric", 100.0);
        metricCollectionService.collectMetrics(testExecutionId, metrics);
        
        verify(performanceMetricService, times(1)).saveMetrics(anyList());
    }

    @Test
    void testStopMonitoring() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);

        // When
        metricCollectionService.stopMonitoring(testExecutionId);

        // Then
        // 验证停止监控后不再收集指标
        Map<String, Double> metrics = Collections.singletonMap("test_metric", 100.0);
        metricCollectionService.collectMetrics(testExecutionId, metrics);
        
        verify(performanceMetricService, never()).saveMetrics(anyList());
    }

    @Test
    void testCollectMetricsAsync_Success() throws Exception {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);

        // When
        CompletableFuture<Void> future = metricCollectionService.collectMetricsAsync(testExecutionId, testMetrics);

        // Then
        assertNotNull(future);
        future.get(); // 等待异步完成
        verify(performanceMetricService, times(1)).saveMetrics(anyList());
    }

    @Test
    void testCollectMetricsAsync_Failure() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);
        doThrow(new RuntimeException("Database error")).when(performanceMetricService).saveMetrics(anyList());

        // When
        CompletableFuture<Void> future = metricCollectionService.collectMetricsAsync(testExecutionId, testMetrics);

        // Then
        assertNotNull(future);
        assertTrue(future.isCompletedExceptionally());
    }

    @Test
    void testCollectMetrics_ActiveExecution() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);

        // When
        metricCollectionService.collectMetrics(testExecutionId, testMetrics);

        // Then
        verify(performanceMetricService, times(1)).saveMetrics(argThat(metrics -> {
            List<PerformanceMetric> metricList = (List<PerformanceMetric>) metrics;
            return metricList.size() == 3 &&
                   metricList.stream().allMatch(m -> m.getExecutionId().equals(testExecutionId));
        }));
        
        verify(alertService, times(3)).evaluateRules(eq(testExecutionId), anyString(), anyDouble());
    }

    @Test
    void testCollectMetrics_InactiveExecution() {
        // Given - 不启动监控

        // When
        metricCollectionService.collectMetrics(testExecutionId, testMetrics);

        // Then
        verify(performanceMetricService, never()).saveMetrics(anyList());
        verify(alertService, never()).evaluateRules(anyString(), anyString(), anyDouble());
    }

    @Test
    void testCollectMetrics_MetricTypeDetection() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);
        Map<String, Double> specificMetrics = new HashMap<>();
        specificMetrics.put("response_time", 150.0);
        specificMetrics.put("cpu_usage", 75.0);
        specificMetrics.put("memory_usage", 60.0);
        specificMetrics.put("throughput", 500.0);
        specificMetrics.put("error_rate", 2.5);

        // When
        metricCollectionService.collectMetrics(testExecutionId, specificMetrics);

        // Then
        verify(performanceMetricService, times(1)).saveMetrics(argThat(metrics -> {
            List<PerformanceMetric> metricList = (List<PerformanceMetric>) metrics;
            
            // 验证指标类型正确识别
            Optional<PerformanceMetric> responseTimeMetric = metricList.stream()
                .filter(m -> m.getMetricName().equals("response_time"))
                .findFirst();
            assertTrue(responseTimeMetric.isPresent());
            assertEquals(PerformanceMetric.MetricType.RESPONSE_TIME, responseTimeMetric.get().getMetricType());
            
            Optional<PerformanceMetric> cpuMetric = metricList.stream()
                .filter(m -> m.getMetricName().equals("cpu_usage"))
                .findFirst();
            assertTrue(cpuMetric.isPresent());
            assertEquals(PerformanceMetric.MetricType.CPU_USAGE, cpuMetric.get().getMetricType());
            
            Optional<PerformanceMetric> throughputMetric = metricList.stream()
                .filter(m -> m.getMetricName().equals("throughput"))
                .findFirst();
            assertTrue(throughputMetric.isPresent());
            assertEquals(PerformanceMetric.MetricType.THROUGHPUT, throughputMetric.get().getMetricType());
            
            return true;
        }));
    }

    @Test
    void testCollectMetrics_MetricUnitDetection() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);
        Map<String, Double> specificMetrics = new HashMap<>();
        specificMetrics.put("response_time", 150.0);
        specificMetrics.put("throughput", 500.0);
        specificMetrics.put("error_rate", 2.5);

        // When
        metricCollectionService.collectMetrics(testExecutionId, specificMetrics);

        // Then
        verify(performanceMetricService, times(1)).saveMetrics(argThat(metrics -> {
            List<PerformanceMetric> metricList = (List<PerformanceMetric>) metrics;
            
            // 验证单位正确识别
            Optional<PerformanceMetric> responseTimeMetric = metricList.stream()
                .filter(m -> m.getMetricName().equals("response_time"))
                .findFirst();
            assertTrue(responseTimeMetric.isPresent());
            assertEquals("ms", responseTimeMetric.get().getMetricUnit());
            
            Optional<PerformanceMetric> throughputMetric = metricList.stream()
                .filter(m -> m.getMetricName().equals("throughput"))
                .findFirst();
            assertTrue(throughputMetric.isPresent());
            assertEquals("req/s", throughputMetric.get().getMetricUnit());
            
            Optional<PerformanceMetric> errorRateMetric = metricList.stream()
                .filter(m -> m.getMetricName().equals("error_rate"))
                .findFirst();
            assertTrue(errorRateMetric.isPresent());
            assertEquals("%", errorRateMetric.get().getMetricUnit());
            
            return true;
        }));
    }

    @Test
    void testCleanupExpiredData() {
        // Given
        List<MonitorConfig> configs = Arrays.asList(
            createMonitorConfig("config1", 30),
            createMonitorConfig("config2", 60)
        );
        when(monitorConfigService.findEnabledConfigs()).thenReturn(configs);

        // When
        metricCollectionService.cleanupExpiredData();

        // Then
        verify(monitorConfigService, times(1)).findEnabledConfigs();
        verify(performanceMetricService, times(2)).cleanupExpiredData(any(LocalDateTime.class));
    }

    @Test
    void testCleanupExpiredData_NoRetentionDays() {
        // Given
        List<MonitorConfig> configs = Arrays.asList(
            createMonitorConfig("config1", null) // 没有设置保留天数
        );
        when(monitorConfigService.findEnabledConfigs()).thenReturn(configs);

        // When
        metricCollectionService.cleanupExpiredData();

        // Then
        verify(monitorConfigService, times(1)).findEnabledConfigs();
        verify(performanceMetricService, never()).cleanupExpiredData(any(LocalDateTime.class));
    }

    @Test
    void testCleanupExpiredData_Exception() {
        // Given
        when(monitorConfigService.findEnabledConfigs()).thenThrow(new RuntimeException("Database error"));

        // When & Then
        assertDoesNotThrow(() -> metricCollectionService.cleanupExpiredData());
        verify(monitorConfigService, times(1)).findEnabledConfigs();
    }

    @Test
    void testCollectSystemMetrics_WithActiveExecutions() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);
        metricCollectionService.startMonitoring("execution_2");

        // When
        metricCollectionService.collectSystemMetrics();

        // Then
        // 应该为每个活跃执行收集系统指标
        verify(performanceMetricService, atLeast(2)).saveMetrics(anyList());
    }

    @Test
    void testCollectSystemMetrics_NoActiveExecutions() {
        // Given - 没有活跃执行

        // When
        metricCollectionService.collectSystemMetrics();

        // Then
        verify(performanceMetricService, never()).saveMetrics(anyList());
    }

    @Test
    void testCheckAlertRules_Success() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);

        // When
        metricCollectionService.collectMetrics(testExecutionId, testMetrics);

        // Then
        verify(alertService, times(1)).evaluateRules(testExecutionId, "response_time", 150.0);
        verify(alertService, times(1)).evaluateRules(testExecutionId, "throughput", 100.0);
        verify(alertService, times(1)).evaluateRules(testExecutionId, "error_rate", 2.5);
    }

    @Test
    void testCheckAlertRules_Exception() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);
        doThrow(new RuntimeException("Alert service error"))
            .when(alertService).evaluateRules(anyString(), anyString(), anyDouble());

        // When & Then
        assertDoesNotThrow(() -> metricCollectionService.collectMetrics(testExecutionId, testMetrics));
        
        // 验证即使告警检查失败，指标仍然保存
        verify(performanceMetricService, times(1)).saveMetrics(anyList());
    }

    @Test
    void testCollectMetrics_EmptyMetrics() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);
        Map<String, Double> emptyMetrics = new HashMap<>();

        // When
        metricCollectionService.collectMetrics(testExecutionId, emptyMetrics);

        // Then
        verify(performanceMetricService, times(1)).saveMetrics(argThat(metrics -> {
            List<PerformanceMetric> metricList = (List<PerformanceMetric>) metrics;
            return metricList.isEmpty();
        }));
    }

    @Test
    void testCollectMetrics_TimestampConsistency() {
        // Given
        metricCollectionService.startMonitoring(testExecutionId);
        LocalDateTime beforeCollection = LocalDateTime.now();

        // When
        metricCollectionService.collectMetrics(testExecutionId, testMetrics);

        // Then
        LocalDateTime afterCollection = LocalDateTime.now();
        verify(performanceMetricService, times(1)).saveMetrics(argThat(metrics -> {
            List<PerformanceMetric> metricList = (List<PerformanceMetric>) metrics;
            
            // 验证所有指标使用相同的时间戳，且在合理范围内
            if (metricList.isEmpty()) return true;
            
            LocalDateTime firstTimestamp = metricList.get(0).getTimestamp();
            boolean allSameTimestamp = metricList.stream()
                .allMatch(m -> m.getTimestamp().equals(firstTimestamp));
            
            boolean timestampInRange = firstTimestamp.isAfter(beforeCollection.minusSeconds(1)) &&
                                     firstTimestamp.isBefore(afterCollection.plusSeconds(1));
            
            return allSameTimestamp && timestampInRange;
        }));
    }

    // 辅助方法
    private MonitorConfig createMonitorConfig(String name, Integer retentionDays) {
        MonitorConfig config = new MonitorConfig();
        config.setConfigName(name);
        config.setRetentionDays(retentionDays);
        config.setEnabled(true);
        return config;
    }
}
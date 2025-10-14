package com.performance.service.impl;

import com.performance.model.PerformanceMetric;
import com.performance.repository.PerformanceMetricRepository;
import com.performance.service.PerformanceMetricService.MetricStatistics;
import com.performance.service.PerformanceMetricService.MetricTrend;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * PerformanceMetricService实现类的单元测试
 */
@ExtendWith(MockitoExtension.class)
class PerformanceMetricServiceImplTest {

    @Mock
    private PerformanceMetricRepository performanceMetricRepository;

    @InjectMocks
    private PerformanceMetricServiceImpl performanceMetricService;

    private PerformanceMetric testMetric;
    private String testExecutionId;
    private String testMetricName;

    @BeforeEach
    void setUp() {
        testExecutionId = "test_execution_123";
        testMetricName = "response_time";
        
        testMetric = new PerformanceMetric();
        testMetric.setId(1L);
        testMetric.setExecutionId(testExecutionId);
        testMetric.setMetricName(testMetricName);
        testMetric.setMetricType(PerformanceMetric.MetricType.RESPONSE_TIME);
        testMetric.setMetricValue(150.0);
        testMetric.setMetricUnit("ms");
        testMetric.setTimestamp(LocalDateTime.now());
    }

    @Test
    void testSaveMetric_Success() {
        // Given
        when(performanceMetricRepository.save(any(PerformanceMetric.class))).thenReturn(testMetric);

        // When
        PerformanceMetric result = performanceMetricService.saveMetric(testMetric);

        // Then
        assertNotNull(result);
        assertEquals(testMetric.getId(), result.getId());
        assertEquals(testMetric.getExecutionId(), result.getExecutionId());
        assertEquals(testMetric.getMetricName(), result.getMetricName());
        verify(performanceMetricRepository, times(1)).save(testMetric);
    }

    @Test
    void testSaveMetric_ValidationFailure() {
        // Given
        PerformanceMetric invalidMetric = new PerformanceMetric();
        invalidMetric.setExecutionId(null); // 无效的执行ID

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            performanceMetricService.saveMetric(invalidMetric);
        });
        
        verify(performanceMetricRepository, never()).save(any());
    }

    @Test
    void testSaveMetrics_BatchSuccess() {
        // Given
        List<PerformanceMetric> metrics = Arrays.asList(
            createTestMetric("metric1", 100.0),
            createTestMetric("metric2", 200.0),
            createTestMetric("metric3", 300.0)
        );
        when(performanceMetricRepository.saveAll(anyList())).thenReturn(metrics);

        // When
        List<PerformanceMetric> result = performanceMetricService.saveMetrics(metrics);

        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        verify(performanceMetricRepository, times(1)).saveAll(metrics);
    }

    @Test
    void testFindById_Found() {
        // Given
        Long metricId = 1L;
        when(performanceMetricRepository.findById(metricId)).thenReturn(Optional.of(testMetric));

        // When
        Optional<PerformanceMetric> result = performanceMetricService.findById(metricId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testMetric.getId(), result.get().getId());
        verify(performanceMetricRepository, times(1)).findById(metricId);
    }

    @Test
    void testFindById_NotFound() {
        // Given
        Long metricId = 999L;
        when(performanceMetricRepository.findById(metricId)).thenReturn(Optional.empty());

        // When
        Optional<PerformanceMetric> result = performanceMetricService.findById(metricId);

        // Then
        assertFalse(result.isPresent());
        verify(performanceMetricRepository, times(1)).findById(metricId);
    }

    @Test
    void testFindByExecutionId() {
        // Given
        List<PerformanceMetric> metrics = Arrays.asList(testMetric);
        when(performanceMetricRepository.findByExecutionId(testExecutionId)).thenReturn(metrics);

        // When
        List<PerformanceMetric> result = performanceMetricService.findByExecutionId(testExecutionId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testExecutionId, result.get(0).getExecutionId());
        verify(performanceMetricRepository, times(1)).findByExecutionId(testExecutionId);
    }

    @Test
    void testFindByExecutionIdWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<PerformanceMetric> page = new PageImpl<>(Arrays.asList(testMetric));
        when(performanceMetricRepository.findByExecutionId(testExecutionId, pageable)).thenReturn(page);

        // When
        Page<PerformanceMetric> result = performanceMetricService.findByExecutionId(testExecutionId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testExecutionId, result.getContent().get(0).getExecutionId());
        verify(performanceMetricRepository, times(1)).findByExecutionId(testExecutionId, pageable);
    }

    @Test
    void testFindByExecutionIdAndMetricType() {
        // Given
        PerformanceMetric.MetricType metricType = PerformanceMetric.MetricType.RESPONSE_TIME;
        List<PerformanceMetric> metrics = Arrays.asList(testMetric);
        when(performanceMetricRepository.findByExecutionIdAndMetricType(testExecutionId, metricType))
            .thenReturn(metrics);

        // When
        List<PerformanceMetric> result = performanceMetricService.findByExecutionIdAndMetricType(
            testExecutionId, metricType);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(metricType, result.get(0).getMetricType());
        verify(performanceMetricRepository, times(1))
            .findByExecutionIdAndMetricType(testExecutionId, metricType);
    }

    @Test
    void testGetMetricStatistics() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusHours(1);
        LocalDateTime endTime = LocalDateTime.now();
        List<PerformanceMetric> metrics = Arrays.asList(
            createTestMetric("test", 100.0),
            createTestMetric("test", 200.0),
            createTestMetric("test", 300.0)
        );
        when(performanceMetricRepository.findByExecutionIdAndMetricNameAndTimestampBetween(
            eq(testExecutionId), eq(testMetricName), any(), any())).thenReturn(metrics);

        // When
        MetricStatistics result = performanceMetricService.getMetricStatistics(
            testExecutionId, testMetricName, startTime, endTime);

        // Then
        assertNotNull(result);
        assertEquals(200.0, result.getAverage(), 0.01);
        assertEquals(300.0, result.getMaximum(), 0.01);
        assertEquals(100.0, result.getMinimum(), 0.01);
        assertEquals(3L, result.getCount());
        assertEquals(600.0, result.getSum(), 0.01);
        assertTrue(result.getStandardDeviation() > 0);
    }

    @Test
    void testGetMetricStatistics_EmptyData() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusHours(1);
        LocalDateTime endTime = LocalDateTime.now();
        when(performanceMetricRepository.findByExecutionIdAndMetricNameAndTimestampBetween(
            any(), any(), any(), any())).thenReturn(Collections.emptyList());

        // When
        MetricStatistics result = performanceMetricService.getMetricStatistics(
            testExecutionId, testMetricName, startTime, endTime);

        // Then
        assertNotNull(result);
        assertEquals(0.0, result.getAverage());
        assertEquals(0.0, result.getMaximum());
        assertEquals(0.0, result.getMinimum());
        assertEquals(0L, result.getCount());
    }

    @Test
    void testGetLatestMetricValue_Found() {
        // Given
        when(performanceMetricRepository.findLatestByExecutionIdAndMetricName(testExecutionId, testMetricName))
            .thenReturn(Optional.of(testMetric));

        // When
        Optional<Double> result = performanceMetricService.getLatestMetricValue(testExecutionId, testMetricName);

        // Then
        assertTrue(result.isPresent());
        assertEquals(150.0, result.get());
        verify(performanceMetricRepository, times(1))
            .findLatestByExecutionIdAndMetricName(testExecutionId, testMetricName);
    }

    @Test
    void testGetLatestMetricValue_NotFound() {
        // Given
        when(performanceMetricRepository.findLatestByExecutionIdAndMetricName(testExecutionId, testMetricName))
            .thenReturn(Optional.empty());

        // When
        Optional<Double> result = performanceMetricService.getLatestMetricValue(testExecutionId, testMetricName);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void testGetMetricTrend_Rising() {
        // Given
        List<PerformanceMetric> trendMetrics = Arrays.asList(
            createTestMetricWithValue(100.0, LocalDateTime.now().minusMinutes(3)),
            createTestMetricWithValue(150.0, LocalDateTime.now().minusMinutes(2)),
            createTestMetricWithValue(200.0, LocalDateTime.now().minusMinutes(1))
        );
        when(performanceMetricRepository.findByExecutionIdAndMetricName(testExecutionId, testMetricName))
            .thenReturn(trendMetrics);

        // When
        MetricTrend result = performanceMetricService.getMetricTrend(testExecutionId, testMetricName, 5);

        // Then
        assertEquals(MetricTrend.RISING, result);
    }

    @Test
    void testGetMetricTrend_Falling() {
        // Given
        List<PerformanceMetric> trendMetrics = Arrays.asList(
            createTestMetricWithValue(200.0, LocalDateTime.now().minusMinutes(3)),
            createTestMetricWithValue(150.0, LocalDateTime.now().minusMinutes(2)),
            createTestMetricWithValue(100.0, LocalDateTime.now().minusMinutes(1))
        );
        when(performanceMetricRepository.findByExecutionIdAndMetricName(testExecutionId, testMetricName))
            .thenReturn(trendMetrics);

        // When
        MetricTrend result = performanceMetricService.getMetricTrend(testExecutionId, testMetricName, 5);

        // Then
        assertEquals(MetricTrend.FALLING, result);
    }

    @Test
    void testGetMetricTrend_Stable() {
        // Given
        List<PerformanceMetric> trendMetrics = Arrays.asList(
            createTestMetricWithValue(150.0, LocalDateTime.now().minusMinutes(3)),
            createTestMetricWithValue(152.0, LocalDateTime.now().minusMinutes(2)),
            createTestMetricWithValue(148.0, LocalDateTime.now().minusMinutes(1))
        );
        when(performanceMetricRepository.findByExecutionIdAndMetricName(testExecutionId, testMetricName))
            .thenReturn(trendMetrics);

        // When
        MetricTrend result = performanceMetricService.getMetricTrend(testExecutionId, testMetricName, 5);

        // Then
        assertEquals(MetricTrend.STABLE, result);
    }

    @Test
    void testGetMetricTrend_InsufficientData() {
        // Given
        List<PerformanceMetric> trendMetrics = Arrays.asList(testMetric);
        when(performanceMetricRepository.findByExecutionIdAndMetricName(testExecutionId, testMetricName))
            .thenReturn(trendMetrics);

        // When
        MetricTrend result = performanceMetricService.getMetricTrend(testExecutionId, testMetricName, 5);

        // Then
        assertEquals(MetricTrend.UNKNOWN, result);
    }

    @Test
    void testDeleteByExecutionId() {
        // When
        performanceMetricService.deleteByExecutionId(testExecutionId);

        // Then
        verify(performanceMetricRepository, times(1)).deleteByExecutionId(testExecutionId);
    }

    @Test
    void testCleanupExpiredData() {
        // Given
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(30);

        // When
        performanceMetricService.cleanupExpiredData(cutoffTime);

        // Then
        verify(performanceMetricRepository, times(1)).deleteByTimestampBefore(cutoffTime);
    }

    @Test
    void testCollectRealTimeMetric() {
        // Given
        String metricName = "cpu_usage";
        PerformanceMetric.MetricType metricType = PerformanceMetric.MetricType.CPU_USAGE;
        Double value = 75.5;
        String unit = "%";
        
        when(performanceMetricRepository.save(any(PerformanceMetric.class))).thenReturn(testMetric);

        // When
        performanceMetricService.collectRealTimeMetric(testExecutionId, metricName, metricType, value, unit);

        // Then
        verify(performanceMetricRepository, times(1)).save(any(PerformanceMetric.class));
    }

    @Test
    void testCollectMetricsBatch() {
        // Given
        Map<String, Double> metrics = new HashMap<>();
        metrics.put("cpu_usage", 75.0);
        metrics.put("memory_usage", 60.0);
        metrics.put("disk_io", 1024.0);
        
        PerformanceMetric.MetricType metricType = PerformanceMetric.MetricType.CUSTOM;
        when(performanceMetricRepository.saveAll(anyList())).thenReturn(Arrays.asList(testMetric));

        // When
        performanceMetricService.collectMetricsBatch(testExecutionId, metrics, metricType);

        // Then
        verify(performanceMetricRepository, times(1)).saveAll(anyList());
    }

    // 辅助方法
    private PerformanceMetric createTestMetric(String metricName, Double value) {
        PerformanceMetric metric = new PerformanceMetric();
        metric.setExecutionId(testExecutionId);
        metric.setMetricName(metricName);
        metric.setMetricValue(value);
        metric.setMetricType(PerformanceMetric.MetricType.RESPONSE_TIME);
        metric.setTimestamp(LocalDateTime.now());
        return metric;
    }

    private PerformanceMetric createTestMetricWithValue(Double value, LocalDateTime timestamp) {
        PerformanceMetric metric = new PerformanceMetric();
        metric.setExecutionId(testExecutionId);
        metric.setMetricName(testMetricName);
        metric.setMetricValue(value);
        metric.setMetricType(PerformanceMetric.MetricType.RESPONSE_TIME);
        metric.setTimestamp(timestamp);
        return metric;
    }
}
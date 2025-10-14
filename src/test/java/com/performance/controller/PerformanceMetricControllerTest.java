package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.common.ApiResponse;
import com.performance.model.PerformanceMetric;
import com.performance.service.PerformanceMetricService;
import com.performance.service.PerformanceMetricService.MetricStatistics;
import com.performance.service.PerformanceMetricService.MetricTrend;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * PerformanceMetricController的单元测试
 */
@ExtendWith(MockitoExtension.class)
@WebMvcTest(PerformanceMetricController.class)
class PerformanceMetricControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PerformanceMetricService performanceMetricService;

    @Autowired
    private ObjectMapper objectMapper;

    private PerformanceMetric testMetric;
    private String testExecutionId;

    @BeforeEach
    void setUp() {
        testExecutionId = "test_execution_123";
        testMetric = new PerformanceMetric();
        testMetric.setId(1L);
        testMetric.setExecutionId(testExecutionId);
        testMetric.setMetricName("response_time");
        testMetric.setMetricType(PerformanceMetric.MetricType.RESPONSE_TIME);
        testMetric.setMetricValue(150.0);
        testMetric.setMetricUnit("ms");
        testMetric.setTimestamp(LocalDateTime.now());
    }

    @Test
    void testSaveMetric_Success() throws Exception {
        // Given
        when(performanceMetricService.saveMetric(any())).thenReturn(testMetric);

        // When & Then
        mockMvc.perform(post("/api/performance-metrics")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testMetric)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.executionId").value(testExecutionId))
                .andExpect(jsonPath("$.data.metricName").value("response_time"))
                .andExpect(jsonPath("$.data.metricValue").value(150.0));

        verify(performanceMetricService, times(1)).saveMetric(any());
    }

    @Test
    void testSaveMetric_ValidationError() throws Exception {
        // Given
        PerformanceMetric invalidMetric = new PerformanceMetric();
        // 缺少必填字段

        // When & Then
        mockMvc.perform(post("/api/performance-metrics")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidMetric)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSaveMetric_ServiceException() throws Exception {
        // Given
        when(performanceMetricService.saveMetric(any()))
                .thenThrow(new RuntimeException("Database error"));

        // When & Then
        mockMvc.perform(post("/api/performance-metrics")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testMetric)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testSaveMetrics_BatchSuccess() throws Exception {
        // Given
        List<PerformanceMetric> metrics = Arrays.asList(testMetric);
        when(performanceMetricService.saveMetrics(anyList())).thenReturn(metrics);

        // When & Then
        mockMvc.perform(post("/api/performance-metrics/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(metrics)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(performanceMetricService, times(1)).saveMetrics(anyList());
    }

    @Test
    void testGetMetricById_Found() throws Exception {
        // Given
        Long metricId = 1L;
        when(performanceMetricService.findById(metricId)).thenReturn(Optional.of(testMetric));

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/{id}", metricId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.executionId").value(testExecutionId));

        verify(performanceMetricService, times(1)).findById(metricId);
    }

    @Test
    void testGetMetricById_NotFound() throws Exception {
        // Given
        Long metricId = 999L;
        when(performanceMetricService.findById(metricId)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/{id}", metricId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        verify(performanceMetricService, times(1)).findById(metricId);
    }

    @Test
    void testGetMetricsByExecutionId() throws Exception {
        // Given
        List<PerformanceMetric> metrics = Arrays.asList(testMetric);
        when(performanceMetricService.findByExecutionId(testExecutionId)).thenReturn(metrics);

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/execution/{executionId}", testExecutionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].executionId").value(testExecutionId));

        verify(performanceMetricService, times(1)).findByExecutionId(testExecutionId);
    }

    @Test
    void testGetMetricsByType() throws Exception {
        // Given
        PerformanceMetric.MetricType metricType = PerformanceMetric.MetricType.RESPONSE_TIME;
        List<PerformanceMetric> metrics = Arrays.asList(testMetric);
        when(performanceMetricService.findByExecutionIdAndMetricType(testExecutionId, metricType))
                .thenReturn(metrics);

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/execution/{executionId}/type/{metricType}", 
                testExecutionId, metricType))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(performanceMetricService, times(1))
                .findByExecutionIdAndMetricType(testExecutionId, metricType);
    }

    @Test
    void testGetMetricsByName() throws Exception {
        // Given
        String metricName = "response_time";
        List<PerformanceMetric> metrics = Arrays.asList(testMetric);
        when(performanceMetricService.findByExecutionIdAndMetricName(testExecutionId, metricName))
                .thenReturn(metrics);

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/execution/{executionId}/metric/{metricName}", 
                testExecutionId, metricName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(performanceMetricService, times(1))
                .findByExecutionIdAndMetricName(testExecutionId, metricName);
    }

    @Test
    void testGetMetricStatistics() throws Exception {
        // Given
        String metricName = "response_time";
        LocalDateTime startTime = LocalDateTime.now().minusHours(1);
        LocalDateTime endTime = LocalDateTime.now();
        
        MetricStatistics statistics = new MetricStatistics();
        statistics.setAverage(150.0);
        statistics.setMaximum(300.0);
        statistics.setMinimum(50.0);
        statistics.setCount(100L);
        statistics.setSum(15000.0);
        statistics.setStandardDeviation(45.5);
        
        when(performanceMetricService.getMetricStatistics(eq(testExecutionId), eq(metricName), 
                any(), any())).thenReturn(statistics);

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/statistics")
                .param("executionId", testExecutionId)
                .param("metricName", metricName)
                .param("startTime", startTime.toString())
                .param("endTime", endTime.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.average").value(150.0))
                .andExpect(jsonPath("$.data.maximum").value(300.0))
                .andExpect(jsonPath("$.data.minimum").value(50.0))
                .andExpect(jsonPath("$.data.count").value(100))
                .andExpect(jsonPath("$.data.standardDeviation").value(45.5));

        verify(performanceMetricService, times(1))
                .getMetricStatistics(eq(testExecutionId), eq(metricName), any(), any());
    }

    @Test
    void testGetTimeSeriesData() throws Exception {
        // Given
        String metricName = "response_time";
        LocalDateTime startTime = LocalDateTime.now().minusHours(1);
        LocalDateTime endTime = LocalDateTime.now();
        List<PerformanceMetric> timeSeries = Arrays.asList(testMetric);
        
        when(performanceMetricService.getTimeSeriesData(eq(testExecutionId), eq(metricName),
                any(), any())).thenReturn(timeSeries);

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/timeseries")
                .param("executionId", testExecutionId)
                .param("metricName", metricName)
                .param("startTime", startTime.toString())
                .param("endTime", endTime.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(1)));

        verify(performanceMetricService, times(1))
                .getTimeSeriesData(eq(testExecutionId), eq(metricName), any(), any());
    }

    @Test
    void testGetLatestMetricValue_Found() throws Exception {
        // Given
        String metricName = "response_time";
        when(performanceMetricService.getLatestMetricValue(testExecutionId, metricName))
                .thenReturn(Optional.of(150.0));

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/latest/{executionId}/{metricName}", 
                testExecutionId, metricName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value(150.0));

        verify(performanceMetricService, times(1))
                .getLatestMetricValue(testExecutionId, metricName);
    }

    @Test
    void testGetLatestMetricValue_NotFound() throws Exception {
        // Given
        String metricName = "response_time";
        when(performanceMetricService.getLatestMetricValue(testExecutionId, metricName))
                .thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/latest/{executionId}/{metricName}", 
                testExecutionId, metricName))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        verify(performanceMetricService, times(1))
                .getLatestMetricValue(testExecutionId, metricName);
    }

    @Test
    void testGetMetricTrend() throws Exception {
        // Given
        String metricName = "response_time";
        int dataPoints = 10;
        when(performanceMetricService.getMetricTrend(testExecutionId, metricName, dataPoints))
                .thenReturn(MetricTrend.RISING);

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/trend/{executionId}/{metricName}", 
                testExecutionId, metricName)
                .param("dataPoints", String.valueOf(dataPoints)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").value("RISING"));

        verify(performanceMetricService, times(1))
                .getMetricTrend(testExecutionId, metricName, dataPoints);
    }

    @Test
    void testGetMetricNames() throws Exception {
        // Given
        List<String> metricNames = Arrays.asList("response_time", "throughput", "error_rate");
        when(performanceMetricService.getMetricNames(testExecutionId)).thenReturn(metricNames);

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/execution/{executionId}/metric-names", testExecutionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data", contains("response_time", "throughput", "error_rate")));

        verify(performanceMetricService, times(1)).getMetricNames(testExecutionId);
    }

    @Test
    void testGetMetricTypes() throws Exception {
        // Given
        List<PerformanceMetric.MetricType> metricTypes = Arrays.asList(
                PerformanceMetric.MetricType.RESPONSE_TIME,
                PerformanceMetric.MetricType.THROUGHPUT
        );
        when(performanceMetricService.getMetricTypes(testExecutionId)).thenReturn(metricTypes);

        // When & Then
        mockMvc.perform(get("/api/performance-metrics/execution/{executionId}/metric-types", testExecutionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data", hasSize(2)));

        verify(performanceMetricService, times(1)).getMetricTypes(testExecutionId);
    }

    @Test
    void testDeleteMetricsByExecutionId() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/performance-metrics/execution/{executionId}", testExecutionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(performanceMetricService, times(1)).deleteByExecutionId(testExecutionId);
    }

    @Test
    void testCollectRealTimeMetric() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        request.put("metricName", "cpu_usage");
        request.put("metricType", "CPU_USAGE");
        request.put("value", 75.5);
        request.put("unit", "%");

        // When & Then
        mockMvc.perform(post("/api/performance-metrics/collect/{executionId}", testExecutionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(performanceMetricService, times(1))
                .collectRealTimeMetric(eq(testExecutionId), eq("cpu_usage"), 
                        eq(PerformanceMetric.MetricType.CPU_USAGE), eq(75.5), eq("%"));
    }

    @Test
    void testCollectMetricsBatch() throws Exception {
        // Given
        Map<String, Object> request = new HashMap<>();
        Map<String, Double> metrics = new HashMap<>();
        metrics.put("cpu_usage", 75.0);
        metrics.put("memory_usage", 60.0);
        request.put("metrics", metrics);
        request.put("metricType", "CUSTOM");

        // When & Then
        mockMvc.perform(post("/api/performance-metrics/collect-batch/{executionId}", testExecutionId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        verify(performanceMetricService, times(1))
                .collectMetricsBatch(eq(testExecutionId), any(), 
                        eq(PerformanceMetric.MetricType.CUSTOM));
    }

    @Test
    void testInvalidRequestParameters() throws Exception {
        // 测试缺少必需参数的请求
        mockMvc.perform(get("/api/performance-metrics/statistics")
                .param("executionId", testExecutionId))
                // 缺少 metricName, startTime, endTime
                .andExpect(status().isBadRequest());
    }

    @Test
    void testInvalidDateFormat() throws Exception {
        // 测试无效的日期格式
        mockMvc.perform(get("/api/performance-metrics/statistics")
                .param("executionId", testExecutionId)
                .param("metricName", "response_time")
                .param("startTime", "invalid-date")
                .param("endTime", "invalid-date"))
                .andExpect(status().isBadRequest());
    }
}
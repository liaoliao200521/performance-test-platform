package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.model.PerformanceTrend;
import com.performance.service.PerformanceTrendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PerformanceTrendController.class)
class PerformanceTrendControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PerformanceTrendService trendService;

    @Autowired
    private ObjectMapper objectMapper;

    private PerformanceTrend trend;

    @BeforeEach
    void setUp() {
        trend = new PerformanceTrend();
        trend.setId(1L);
        trend.setTrendName("Response Time Trend");
        trend.setMetricName("responseTime");
        trend.setTrendStatus(PerformanceTrend.TrendStatus.COMPLETED);
        trend.setAnalysisPeriodType(PerformanceTrend.AnalysisPeriodType.DAILY);
        trend.setTrendDirection(PerformanceTrend.TrendDirection.INCREASING);
        trend.setTrendStrength(0.75);
        trend.setCorrelationCoefficient(0.85);
        trend.setMeanValue(150.0);
        trend.setStandardDeviation(25.0);
        trend.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void saveTrend_ShouldReturnCreated_WhenValidTrend() throws Exception {
        when(trendService.saveTrend(any(PerformanceTrend.class))).thenReturn(trend);

        mockMvc.perform(post("/api/trends")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(trend)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.trendName").value("Response Time Trend"));
    }

    @Test
    void getTrendById_ShouldReturnTrend_WhenTrendExists() throws Exception {
        when(trendService.findById(1L)).thenReturn(Optional.of(trend));

        mockMvc.perform(get("/api/trends/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.trendName").value("Response Time Trend"));
    }

    @Test
    void getTrendById_ShouldReturnNotFound_WhenTrendNotExists() throws Exception {
        when(trendService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/trends/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllTrends_ShouldReturnPageOfTrends() throws Exception {
        Page<PerformanceTrend> page = new PageImpl<>(Arrays.asList(trend), PageRequest.of(0, 10), 1);
        when(trendService.findAll(any())).thenReturn(page);

        mockMvc.perform(get("/api/trends?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].trendName").value("Response Time Trend"));
    }

    @Test
    void getTrendsByMetric_ShouldReturnListOfTrends() throws Exception {
        when(trendService.findByMetricName("responseTime")).thenReturn(Arrays.asList(trend));

        mockMvc.perform(get("/api/trends/metric/responseTime"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].metricName").value("responseTime"));
    }

    @Test
    void createTrend_ShouldReturnCreated_WhenSuccessful() throws Exception {
        when(trendService.createTrend(anyString(), anyString(), any())).thenReturn(trend);

        mockMvc.perform(post("/api/trends/create")
                .param("trendName", "Test Trend")
                .param("metricName", "responseTime")
                .param("analysisPeriodType", "DAILY"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.trendName").value("Response Time Trend"));
    }

    @Test
    void startTrendAnalysis_ShouldReturnOk_WhenSuccessful() throws Exception {
        when(trendService.startTrendAnalysis(anyLong(), anyString())).thenReturn(trend);

        mockMvc.perform(post("/api/trends/1/start")
                .param("analyzedBy", "testUser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trendStatus").value("ANALYZING"));
    }

    @Test
    void deleteTrend_ShouldReturnNoContent_WhenSuccessful() throws Exception {
        mockMvc.perform(delete("/api/trends/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getTrendStatistics_ShouldReturnStatistics() throws Exception {
        PerformanceTrend.TrendStatistics statistics = new PerformanceTrend.TrendStatistics();
        statistics.setTotalTrends(10);
        statistics.setCompletedTrends(8);
        statistics.setFailedTrends(2);
        when(trendService.getTrendStatistics()).thenReturn(statistics);

        mockMvc.perform(get("/api/trends/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTrends").value(10));
    }
}
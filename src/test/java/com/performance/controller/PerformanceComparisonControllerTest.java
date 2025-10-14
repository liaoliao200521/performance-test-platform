package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.model.PerformanceComparison;
import com.performance.service.PerformanceComparisonService;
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

@WebMvcTest(PerformanceComparisonController.class)
class PerformanceComparisonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PerformanceComparisonService comparisonService;

    @Autowired
    private ObjectMapper objectMapper;

    private PerformanceComparison comparison;

    @BeforeEach
    void setUp() {
        comparison = new PerformanceComparison();
        comparison.setId(1L);
        comparison.setComparisonName("Version Comparison");
        comparison.setBaselineExecutionId("exec-001");
        comparison.setTargetExecutionId("exec-002");
        comparison.setComparisonStatus(PerformanceComparison.ComparisonStatus.COMPLETED);
        comparison.setComparisonType(PerformanceComparison.ComparisonType.VERSION_COMPARISON);
        comparison.setResponseTimeChangePercent(-10.0);
        comparison.setTpsChangePercent(5.0);
        comparison.setOverallPerformanceChange(PerformanceComparison.PerformanceChange.IMPROVED);
        comparison.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void saveComparison_ShouldReturnCreated_WhenValidComparison() throws Exception {
        when(comparisonService.saveComparison(any(PerformanceComparison.class))).thenReturn(comparison);

        mockMvc.perform(post("/api/comparisons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(comparison)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.comparisonName").value("Version Comparison"));
    }

    @Test
    void getComparisonById_ShouldReturnComparison_WhenComparisonExists() throws Exception {
        when(comparisonService.findById(1L)).thenReturn(Optional.of(comparison));

        mockMvc.perform(get("/api/comparisons/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.comparisonName").value("Version Comparison"));
    }

    @Test
    void getComparisonById_ShouldReturnNotFound_WhenComparisonNotExists() throws Exception {
        when(comparisonService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/comparisons/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllComparisons_ShouldReturnPageOfComparisons() throws Exception {
        Page<PerformanceComparison> page = new PageImpl<>(Arrays.asList(comparison), PageRequest.of(0, 10), 1);
        when(comparisonService.findAll(any())).thenReturn(page);

        mockMvc.perform(get("/api/comparisons?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].comparisonName").value("Version Comparison"));
    }

    @Test
    void getComparisonsByBaseline_ShouldReturnListOfComparisons() throws Exception {
        when(comparisonService.findByBaselineExecutionId("exec-001")).thenReturn(Arrays.asList(comparison));

        mockMvc.perform(get("/api/comparisons/baseline/exec-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].baselineExecutionId").value("exec-001"));
    }

    @Test
    void createComparison_ShouldReturnCreated_WhenSuccessful() throws Exception {
        when(comparisonService.createComparison(anyString(), anyString(), anyString(), any())).thenReturn(comparison);

        mockMvc.perform(post("/api/comparisons/create")
                .param("comparisonName", "Test Comparison")
                .param("baselineExecutionId", "exec-001")
                .param("targetExecutionId", "exec-002")
                .param("comparisonType", "VERSION_COMPARISON"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comparisonName").value("Version Comparison"));
    }

    @Test
    void startComparison_ShouldReturnOk_WhenSuccessful() throws Exception {
        when(comparisonService.startComparison(anyLong(), anyString())).thenReturn(comparison);

        mockMvc.perform(post("/api/comparisons/1/start")
                .param("executedBy", "testUser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comparisonStatus").value("PROCESSING"));
    }

    @Test
    void deleteComparison_ShouldReturnNoContent_WhenSuccessful() throws Exception {
        mockMvc.perform(delete("/api/comparisons/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getComparisonStatistics_ShouldReturnStatistics() throws Exception {
        PerformanceComparison.ComparisonStatistics statistics = new PerformanceComparison.ComparisonStatistics();
        statistics.setTotalComparisons(10);
        statistics.setCompletedComparisons(8);
        statistics.setFailedComparisons(2);
        when(comparisonService.getComparisonStatistics()).thenReturn(statistics);

        mockMvc.perform(get("/api/comparisons/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalComparisons").value(10));
    }
}
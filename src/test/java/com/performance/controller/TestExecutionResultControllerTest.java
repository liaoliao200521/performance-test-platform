package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.model.TestExecutionResult;
import com.performance.service.TestExecutionResultService;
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

@WebMvcTest(TestExecutionResultController.class)
class TestExecutionResultControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TestExecutionResultService executionResultService;

    @Autowired
    private ObjectMapper objectMapper;

    private TestExecutionResult testResult;

    @BeforeEach
    void setUp() {
        testResult = new TestExecutionResult();
        testResult.setId(1L);
        testResult.setExecutionId("exec-001");
        testResult.setTestScenario("Login Test");
        testResult.setExecutionStatus(TestExecutionResult.ExecutionStatus.COMPLETED);
        testResult.setStartTime(LocalDateTime.now());
        testResult.setTotalRequests(1000L);
        testResult.setSuccessfulRequests(950L);
        testResult.setFailedRequests(50L);
        testResult.setErrorRate(5.0);
        testResult.setAvgResponseTime(150.0);
        testResult.setAvgTps(50.0);
    }

    @Test
    void saveResult_ShouldReturnCreated_WhenValidResult() throws Exception {
        when(executionResultService.saveResult(any(TestExecutionResult.class))).thenReturn(testResult);

        mockMvc.perform(post("/api/execution-results")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testResult)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.executionId").value("exec-001"));
    }

    @Test
    void getResultById_ShouldReturnResult_WhenResultExists() throws Exception {
        when(executionResultService.findById(1L)).thenReturn(Optional.of(testResult));

        mockMvc.perform(get("/api/execution-results/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.executionId").value("exec-001"));
    }

    @Test
    void getResultById_ShouldReturnNotFound_WhenResultNotExists() throws Exception {
        when(executionResultService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/execution-results/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getResultByExecutionId_ShouldReturnResult_WhenResultExists() throws Exception {
        when(executionResultService.findByExecutionId("exec-001")).thenReturn(Optional.of(testResult));

        mockMvc.perform(get("/api/execution-results/execution/exec-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.executionId").value("exec-001"));
    }

    @Test
    void getAllResults_ShouldReturnPageOfResults() throws Exception {
        Page<TestExecutionResult> page = new PageImpl<>(Arrays.asList(testResult), PageRequest.of(0, 10), 1);
        when(executionResultService.findLatestExecutions(any())).thenReturn(page);

        mockMvc.perform(get("/api/execution-results?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].executionId").value("exec-001"));
    }

    @Test
    void getResultsByScenario_ShouldReturnListOfResults() throws Exception {
        when(executionResultService.findByTestScenario("Login Test")).thenReturn(Arrays.asList(testResult));

        mockMvc.perform(get("/api/execution-results/scenario/Login Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].testScenario").value("Login Test"));
    }

    @Test
    void updateExecutionStatus_ShouldReturnOk_WhenSuccessful() throws Exception {
        mockMvc.perform(put("/api/execution-results/exec-001/status")
                .param("status", "COMPLETED"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteResult_ShouldReturnNoContent_WhenSuccessful() throws Exception {
        mockMvc.perform(delete("/api/execution-results/1"))
                .andExpect(status().isNoContent());
    }
}
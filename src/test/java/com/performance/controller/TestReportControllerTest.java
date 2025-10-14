package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.model.TestReport;
import com.performance.service.TestReportService;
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

@WebMvcTest(TestReportController.class)
class TestReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TestReportService reportService;

    @Autowired
    private ObjectMapper objectMapper;

    private TestReport testReport;

    @BeforeEach
    void setUp() {
        testReport = new TestReport();
        testReport.setId(1L);
        testReport.setExecutionId("exec-001");
        testReport.setReportName("Login Test Report");
        testReport.setReportType(TestReport.ReportType.DETAILED);
        testReport.setReportStatus(TestReport.ReportStatus.COMPLETED);
        testReport.setReportFormat(TestReport.ReportFormat.HTML);
        testReport.setPerformanceScore(85);
        testReport.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void saveReport_ShouldReturnCreated_WhenValidReport() throws Exception {
        when(reportService.saveReport(any(TestReport.class))).thenReturn(testReport);

        mockMvc.perform(post("/api/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testReport)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.reportName").value("Login Test Report"));
    }

    @Test
    void getReportById_ShouldReturnReport_WhenReportExists() throws Exception {
        when(reportService.findById(1L)).thenReturn(Optional.of(testReport));

        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.reportName").value("Login Test Report"));
    }

    @Test
    void getReportById_ShouldReturnNotFound_WhenReportNotExists() throws Exception {
        when(reportService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getReportByExecutionId_ShouldReturnReport_WhenReportExists() throws Exception {
        when(reportService.findByExecutionId("exec-001")).thenReturn(Optional.of(testReport));

        mockMvc.perform(get("/api/reports/execution/exec-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.executionId").value("exec-001"));
    }

    @Test
    void getAllReports_ShouldReturnPageOfReports() throws Exception {
        Page<TestReport> page = new PageImpl<>(Arrays.asList(testReport), PageRequest.of(0, 10), 1);
        when(reportService.findAll(any())).thenReturn(page);

        mockMvc.perform(get("/api/reports?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].reportName").value("Login Test Report"));
    }

    @Test
    void getReportsByName_ShouldReturnListOfReports() throws Exception {
        when(reportService.findByReportName("Login Test Report")).thenReturn(Arrays.asList(testReport));

        mockMvc.perform(get("/api/reports/name/Login Test Report"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reportName").value("Login Test Report"));
    }

    @Test
    void generateReport_ShouldReturnCreated_WhenSuccessful() throws Exception {
        when(reportService.generateReport(anyString(), anyString(), any(), any())).thenReturn(testReport);

        mockMvc.perform(post("/api/reports/generate")
                .param("executionId", "exec-001")
                .param("reportName", "Test Report")
                .param("reportType", "DETAILED")
                .param("reportFormat", "HTML"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportName").value("Login Test Report"));
    }

    @Test
    void updateReportStatus_ShouldReturnOk_WhenSuccessful() throws Exception {
        when(reportService.updateReportStatus(anyLong(), any())).thenReturn(testReport);

        mockMvc.perform(put("/api/reports/1/status")
                .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportStatus").value("COMPLETED"));
    }

    @Test
    void deleteReport_ShouldReturnNoContent_WhenSuccessful() throws Exception {
        mockMvc.perform(delete("/api/reports/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getReportStatistics_ShouldReturnStatistics() throws Exception {
        TestReport.ReportStatistics statistics = new TestReport.ReportStatistics();
        statistics.setTotalReports(10);
        statistics.setCompletedReports(8);
        statistics.setFailedReports(2);
        when(reportService.getReportStatistics()).thenReturn(statistics);

        mockMvc.perform(get("/api/reports/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReports").value(10));
    }
}
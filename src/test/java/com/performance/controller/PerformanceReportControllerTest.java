package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.report.PerformanceReport;
import com.performance.service.PerformanceReportService;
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

@WebMvcTest(PerformanceReportController.class)
class PerformanceReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PerformanceReportService reportService;

    @Autowired
    private ObjectMapper objectMapper;

    private PerformanceReport report;

    @BeforeEach
    void setUp() {
        report = new PerformanceReport();
        report.setId(1L);
        report.setReportName("Performance Test Report");
        report.setExecutionId("exec-001");
        report.setReportType(PerformanceReport.ReportType.DETAILED);
        report.setReportFormat(PerformanceReport.ReportFormat.HTML);
        report.setReportStatus(PerformanceReport.ReportStatus.COMPLETED);
        report.setReportContent("{\"data\": \"test\"}");
        report.setFilePath("/reports/test.html");
        report.setFileSize(1024L);
        report.setPerformanceScore(85);
        report.setGeneratedBy("admin");
        report.setGenerationStartTime(LocalDateTime.now().minusMinutes(10));
        report.setGenerationEndTime(LocalDateTime.now());
        report.setGenerationDurationMs(60000L);
        report.setDownloadCount(5);
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void saveReport_ShouldReturnCreated_WhenValidReport() throws Exception {
        when(reportService.saveReport(any(PerformanceReport.class))).thenReturn(report);

        mockMvc.perform(post("/api/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(report)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.reportName").value("Performance Test Report"));
    }

    @Test
    void getReportById_ShouldReturnReport_WhenReportExists() throws Exception {
        when(reportService.findById(1L)).thenReturn(Optional.of(report));

        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.reportName").value("Performance Test Report"));
    }

    @Test
    void getReportById_ShouldReturnNotFound_WhenReportNotExists() throws Exception {
        when(reportService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllReports_ShouldReturnPageOfReports() throws Exception {
        Page<PerformanceReport> page = new PageImpl<>(Arrays.asList(report), PageRequest.of(0, 10), 1);
        when(reportService.findAll(any())).thenReturn(page);

        mockMvc.perform(get("/api/reports?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].reportName").value("Performance Test Report"));
    }

    @Test
    void getReportsByExecutionId_ShouldReturnListOfReports() throws Exception {
        when(reportService.findByExecutionId("exec-001")).thenReturn(Arrays.asList(report));

        mockMvc.perform(get("/api/reports/execution/exec-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].executionId").value("exec-001"));
    }

    @Test
    void generateReport_ShouldReturnCreated_WhenSuccessful() throws Exception {
        when(reportService.generateReport(anyString(), anyString(), any(), any())).thenReturn(report);

        mockMvc.perform(post("/api/reports/generate")
                .param("executionId", "exec-001")
                .param("reportName", "Test Report")
                .param("reportType", "DETAILED")
                .param("reportFormat", "HTML"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportName").value("Performance Test Report"));
    }

    @Test
    void updateReportStatus_ShouldReturnOk_WhenSuccessful() throws Exception {
        when(reportService.updateReportStatus(anyLong(), any())).thenReturn(report);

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
        PerformanceReportService.ReportStatistics statistics = new PerformanceReportService.ReportStatistics();
        statistics.setTotalReports(10);
        statistics.setCompletedReports(8);
        statistics.setFailedReports(1);
        statistics.setGeneratingReports(1);
        statistics.setAvgGenerationTime(5000.0);
        statistics.setTotalDownloads(50);
        statistics.setAvgPerformanceScore(85.0);
        when(reportService.getReportStatistics()).thenReturn(statistics);

        mockMvc.perform(get("/api/reports/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalReports").value(10));
    }
}
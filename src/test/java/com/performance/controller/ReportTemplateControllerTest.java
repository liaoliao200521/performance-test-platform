package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.report.ReportTemplate;
import com.performance.service.ReportTemplateService;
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

@WebMvcTest(ReportTemplateController.class)
class ReportTemplateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportTemplateService templateService;

    @Autowired
    private ObjectMapper objectMapper;

    private ReportTemplate template;

    @BeforeEach
    void setUp() {
        template = new ReportTemplate();
        template.setId(1L);
        template.setTemplateName("Performance Report Template");
        template.setTemplateType("PERFORMANCE");
        template.setTemplateContent("{\"title\": \"Performance Report\"}");
        template.setDescription("Template for performance reports");
        template.setIsDefault(true);
        template.setCreatedBy("admin");
        template.setCreatedAt(LocalDateTime.now());
        template.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void saveTemplate_ShouldReturnCreated_WhenValidTemplate() throws Exception {
        when(templateService.saveTemplate(any(ReportTemplate.class))).thenReturn(template);

        mockMvc.perform(post("/api/report-templates")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(template)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.templateName").value("Performance Report Template"));
    }

    @Test
    void getTemplateById_ShouldReturnTemplate_WhenTemplateExists() throws Exception {
        when(templateService.findById(1L)).thenReturn(Optional.of(template));

        mockMvc.perform(get("/api/report-templates/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.templateName").value("Performance Report Template"));
    }

    @Test
    void getTemplateById_ShouldReturnNotFound_WhenTemplateNotExists() throws Exception {
        when(templateService.findById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/report-templates/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllTemplates_ShouldReturnPageOfTemplates() throws Exception {
        Page<ReportTemplate> page = new PageImpl<>(Arrays.asList(template), PageRequest.of(0, 10), 1);
        when(templateService.findAll(any())).thenReturn(page);

        mockMvc.perform(get("/api/report-templates?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].templateName").value("Performance Report Template"));
    }

    @Test
    void getTemplatesByName_ShouldReturnListOfTemplates() throws Exception {
        when(templateService.findByTemplateName("Performance Report Template")).thenReturn(Arrays.asList(template));

        mockMvc.perform(get("/api/report-templates/name/Performance Report Template"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].templateName").value("Performance Report Template"));
    }

    @Test
    void getTemplatesByType_ShouldReturnListOfTemplates() throws Exception {
        when(templateService.findByTemplateType("PERFORMANCE")).thenReturn(Arrays.asList(template));

        mockMvc.perform(get("/api/report-templates/type/PERFORMANCE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].templateType").value("PERFORMANCE"));
    }

    @Test
    void setAsDefault_ShouldReturnOk_WhenSuccessful() throws Exception {
        when(templateService.setAsDefault(1L)).thenReturn(template);

        mockMvc.perform(post("/api/report-templates/1/default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void unsetAsDefault_ShouldReturnOk_WhenSuccessful() throws Exception {
        when(templateService.unsetAsDefault(1L)).thenReturn(template);

        mockMvc.perform(delete("/api/report-templates/1/default"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void deleteTemplate_ShouldReturnNoContent_WhenSuccessful() throws Exception {
        mockMvc.perform(delete("/api/report-templates/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getTemplateStatistics_ShouldReturnStatistics() throws Exception {
        ReportTemplateService.TemplateStatistics statistics = new ReportTemplateService.TemplateStatistics();
        statistics.setTotalTemplates(10);
        statistics.setDefaultTemplates(2);
        statistics.setTemplateTypes(5);
        when(templateService.getTemplateStatistics()).thenReturn(statistics);

        mockMvc.perform(get("/api/report-templates/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTemplates").value(10));
    }
}
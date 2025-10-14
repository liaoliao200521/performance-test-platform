package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.report.ExperienceRepository;
import com.performance.service.ExperienceRepositoryService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ExperienceRepositoryController.class)
class ExperienceRepositoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExperienceRepositoryService experienceService;

    @Autowired
    private ObjectMapper objectMapper;

    private ExperienceRepository experience;

    @BeforeEach
    void setUp() {
        experience = new ExperienceRepository();
        experience.setId(1L);
        experience.setTitle("JVM Tuning Experience");
        experience.setCategory("Performance Optimization");
        experience.setProblemDescription("High memory usage in performance tests");
        experience.setSolution("Adjusted JVM heap size and garbage collection parameters");
        experience.setRelatedTechnologies("Java, JVM, GC");
        experience.setImportanceLevel(4);
        experience.setUsageFrequency(15);
        experience.setCreatedBy("admin");
        experience.setIsPublic(true);
        experience.setCreatedAt(LocalDateTime.now());
        experience.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void saveExperience_ShouldReturnCreated_WhenValidExperience() throws Exception {
        when(experienceService.saveExperience(any(ExperienceRepository.class))).thenReturn(experience);

        mockMvc.perform(post("/api/experiences")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(experience)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("JVM Tuning Experience"));
    }

    @Test
    void getExperienceById_ShouldReturnExperience_WhenExperienceExists() throws Exception {
        when(experienceService.findById(1L)).thenReturn(experience);

        mockMvc.perform(get("/api/experiences/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("JVM Tuning Experience"));
    }

    @Test
    void getExperienceById_ShouldReturnNotFound_WhenExperienceNotExists() throws Exception {
        when(experienceService.findById(1L)).thenThrow(new RuntimeException("Experience not found"));

        mockMvc.perform(get("/api/experiences/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllExperiences_ShouldReturnPageOfExperiences() throws Exception {
        Page<ExperienceRepository> page = new PageImpl<>(Arrays.asList(experience), PageRequest.of(0, 10), 1);
        when(experienceService.findAll(any())).thenReturn(page);

        mockMvc.perform(get("/api/experiences?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("JVM Tuning Experience"));
    }

    @Test
    void getExperiencesByCategory_ShouldReturnListOfExperiences() throws Exception {
        when(experienceService.findByCategory("Performance Optimization")).thenReturn(Arrays.asList(experience));

        mockMvc.perform(get("/api/experiences/category/Performance Optimization"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].category").value("Performance Optimization"));
    }

    @Test
    void getPublicExperiences_ShouldReturnListOfExperiences() throws Exception {
        when(experienceService.findPublicExperiences()).thenReturn(Arrays.asList(experience));

        mockMvc.perform(get("/api/experiences/public"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].isPublic").value(true));
    }

    @Test
    void incrementUsageFrequency_ShouldReturnOk_WhenSuccessful() throws Exception {
        when(experienceService.incrementUsageFrequency(1L)).thenReturn(experience);

        mockMvc.perform(post("/api/experiences/1/usage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void deleteExperience_ShouldReturnNoContent_WhenSuccessful() throws Exception {
        mockMvc.perform(delete("/api/experiences/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getExperienceStatistics_ShouldReturnStatistics() throws Exception {
        ExperienceRepositoryService.ExperienceStatistics statistics = new ExperienceRepositoryService.ExperienceStatistics();
        statistics.setTotalExperiences(20);
        statistics.setPublicExperiences(15);
        statistics.setAvgImportanceLevel(3.5);
        statistics.setTotalUsageFrequency(150);
        statistics.setTotalCategories(5);
        when(experienceService.getExperienceStatistics()).thenReturn(statistics);

        mockMvc.perform(get("/api/experiences/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalExperiences").value(20));
    }
}
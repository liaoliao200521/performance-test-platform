package com.performance.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.performance.model.TestScenario;
import com.performance.service.TestScenarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TestScenarioController.class)
class TestScenarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TestScenarioService testScenarioService;

    @Autowired
    private ObjectMapper objectMapper;

    private TestScenario testScenario;

    @BeforeEach
    void setUp() {
        testScenario = new TestScenario();
        testScenario.setId(1L);
        testScenario.setName("Test Scenario");
        testScenario.setDescription("Test Description");
    }

    @Test
    void createTestScenario_shouldReturnCreatedScenario() throws Exception {
        // Given
        when(testScenarioService.createTestScenario(any(TestScenario.class))).thenReturn(testScenario);

        // When & Then
        mockMvc.perform(post("/api/test-scenarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testScenario)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Scenario"));

        verify(testScenarioService, times(1)).createTestScenario(any(TestScenario.class));
    }

    @Test
    void getTestScenarioById_shouldReturnScenarioWhenExists() throws Exception {
        // Given
        when(testScenarioService.getTestScenarioById(1L)).thenReturn(Optional.of(testScenario));

        // When & Then
        mockMvc.perform(get("/api/test-scenarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Scenario"));

        verify(testScenarioService, times(1)).getTestScenarioById(1L);
    }

    @Test
    void getTestScenarioById_shouldReturnNotFoundWhenNotExists() throws Exception {
        // Given
        when(testScenarioService.getTestScenarioById(1L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/test-scenarios/1"))
                .andExpect(status().isNotFound());

        verify(testScenarioService, times(1)).getTestScenarioById(1L);
    }

    @Test
    void getAllTestScenarios_shouldReturnAllScenarios() throws Exception {
        // Given
        TestScenario scenario1 = new TestScenario();
        scenario1.setId(1L);
        scenario1.setName("Test Scenario 1");

        TestScenario scenario2 = new TestScenario();
        scenario2.setId(2L);
        scenario2.setName("Test Scenario 2");

        when(testScenarioService.getAllTestScenarios()).thenReturn(Arrays.asList(scenario1, scenario2));

        // When & Then
        mockMvc.perform(get("/api/test-scenarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Test Scenario 1"))
                .andExpect(jsonPath("$[1].id").value(2L))
                .andExpect(jsonPath("$[1].name").value("Test Scenario 2"));

        verify(testScenarioService, times(1)).getAllTestScenarios();
    }

    @Test
    void updateTestScenario_shouldReturnUpdatedScenario() throws Exception {
        // Given
        when(testScenarioService.updateTestScenario(eq(1L), any(TestScenario.class))).thenReturn(testScenario);

        // When & Then
        mockMvc.perform(put("/api/test-scenarios/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testScenario)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Scenario"));

        verify(testScenarioService, times(1)).updateTestScenario(eq(1L), any(TestScenario.class));
    }

    @Test
    void deleteTestScenario_shouldReturnSuccessMessage() throws Exception {
        // Given
        doNothing().when(testScenarioService).deleteTestScenario(1L);

        // When & Then
        mockMvc.perform(delete("/api/test-scenarios/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("测试场景删除成功"));

        verify(testScenarioService, times(1)).deleteTestScenario(1L);
    }

    @Test
    void getTestScenariosByName_shouldReturnMatchingScenarios() throws Exception {
        // Given
        TestScenario scenario1 = new TestScenario();
        scenario1.setId(1L);
        scenario1.setName("Test Scenario 1");

        TestScenario scenario2 = new TestScenario();
        scenario2.setId(2L);
        scenario2.setName("Another Test Scenario");

        when(testScenarioService.getTestScenariosByName("test"))
                .thenReturn(Arrays.asList(scenario1, scenario2));

        // When & Then
        mockMvc.perform(get("/api/test-scenarios/search/name")
                .param("name", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(testScenarioService, times(1)).getTestScenariosByName("test");
    }

    @Test
    void copyTestScenario_shouldReturnCopiedScenario() throws Exception {
        // Given
        TestScenario copiedScenario = new TestScenario();
        copiedScenario.setId(2L);
        copiedScenario.setName("Copied Scenario");

        when(testScenarioService.copyTestScenario(1L, "Copied Scenario", "testuser"))
                .thenReturn(copiedScenario);

        // When & Then
        mockMvc.perform(post("/api/test-scenarios/1/copy")
                .param("newName", "Copied Scenario")
                .param("creator", "testuser"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2L))
                .andExpect(jsonPath("$.name").value("Copied Scenario"));

        verify(testScenarioService, times(1)).copyTestScenario(1L, "Copied Scenario", "testuser");
    }
}
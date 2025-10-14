package com.performance.service;

import com.performance.model.TestScenario;
import com.performance.repository.TestScenarioRepository;
import com.performance.service.impl.TestScenarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TestScenarioServiceTest {

    @Mock
    private TestScenarioRepository testScenarioRepository;

    @InjectMocks
    private TestScenarioServiceImpl testScenarioService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createTestScenario_shouldCreateScenario() {
        // Given
        TestScenario scenario = new TestScenario();
        scenario.setName("Test Scenario");
        scenario.setPriority(1);
        scenario.setEnabled(true);

        when(testScenarioRepository.save(any(TestScenario.class))).thenReturn(scenario);

        // When
        TestScenario result = testScenarioService.createTestScenario(scenario);

        // Then
        assertNotNull(result);
        assertEquals("Test Scenario", result.getName());
        verify(testScenarioRepository, times(1)).save(scenario);
    }

    @Test
    void getTestScenarioById_shouldReturnScenarioWhenExists() {
        // Given
        Long id = 1L;
        TestScenario scenario = new TestScenario();
        scenario.setId(id);
        scenario.setName("Test Scenario");

        when(testScenarioRepository.findById(id)).thenReturn(Optional.of(scenario));

        // When
        Optional<TestScenario> result = testScenarioService.getTestScenarioById(id);

        // Then
        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
        assertEquals("Test Scenario", result.get().getName());
    }

    @Test
    void getTestScenarioById_shouldReturnEmptyWhenNotExists() {
        // Given
        Long id = 1L;
        when(testScenarioRepository.findById(id)).thenReturn(Optional.empty());

        // When
        Optional<TestScenario> result = testScenarioService.getTestScenarioById(id);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void getAllTestScenarios_shouldReturnAllScenarios() {
        // Given
        TestScenario scenario1 = new TestScenario();
        scenario1.setId(1L);
        scenario1.setName("Test Scenario 1");

        TestScenario scenario2 = new TestScenario();
        scenario2.setId(2L);
        scenario2.setName("Test Scenario 2");

        List<TestScenario> scenarios = Arrays.asList(scenario1, scenario2);
        when(testScenarioRepository.findAll()).thenReturn(scenarios);

        // When
        List<TestScenario> result = testScenarioService.getAllTestScenarios();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Test Scenario 1", result.get(0).getName());
        assertEquals("Test Scenario 2", result.get(1).getName());
    }

    @Test
    void getTestScenarios_shouldReturnPageOfScenarios() {
        // Given
        TestScenario scenario1 = new TestScenario();
        scenario1.setId(1L);
        scenario1.setName("Test Scenario 1");

        TestScenario scenario2 = new TestScenario();
        scenario2.setId(2L);
        scenario2.setName("Test Scenario 2");

        List<TestScenario> scenarios = Arrays.asList(scenario1, scenario2);
        Page<TestScenario> scenarioPage = new PageImpl<>(scenarios);
        Pageable pageable = PageRequest.of(0, 10);

        when(testScenarioRepository.findAll(pageable)).thenReturn(scenarioPage);

        // When
        Page<TestScenario> result = testScenarioService.getTestScenarios(pageable);

        // Then
        assertNotNull(result);
        assertEquals(2, result.getContent().size());
    }

    @Test
    void updateTestScenario_shouldUpdateScenario() {
        // Given
        Long id = 1L;
        TestScenario existingScenario = new TestScenario();
        existingScenario.setId(id);
        existingScenario.setName("Old Name");
        existingScenario.setDescription("Old Description");

        TestScenario updatedScenario = new TestScenario();
        updatedScenario.setName("New Name");
        updatedScenario.setDescription("New Description");

        when(testScenarioRepository.findById(id)).thenReturn(Optional.of(existingScenario));
        when(testScenarioRepository.save(any(TestScenario.class))).thenReturn(existingScenario);

        // When
        TestScenario result = testScenarioService.updateTestScenario(id, updatedScenario);

        // Then
        assertNotNull(result);
        assertEquals("New Name", result.getName());
        assertEquals("New Description", result.getDescription());
        verify(testScenarioRepository, times(1)).save(existingScenario);
    }

    @Test
    void updateTestScenario_shouldThrowExceptionWhenNotExists() {
        // Given
        Long id = 1L;
        TestScenario scenario = new TestScenario();

        when(testScenarioRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> testScenarioService.updateTestScenario(id, scenario));
        assertEquals("测试场景不存在: " + id, exception.getMessage());
    }

    @Test
    void deleteTestScenario_shouldDeleteScenario() {
        // Given
        Long id = 1L;
        when(testScenarioRepository.existsById(id)).thenReturn(true);

        // When
        testScenarioService.deleteTestScenario(id);

        // Then
        verify(testScenarioRepository, times(1)).deleteById(id);
    }

    @Test
    void deleteTestScenario_shouldThrowExceptionWhenNotExists() {
        // Given
        Long id = 1L;
        when(testScenarioRepository.existsById(id)).thenReturn(false);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, 
            () -> testScenarioService.deleteTestScenario(id));
        assertEquals("测试场景不存在: " + id, exception.getMessage());
    }

    @Test
    void getTestScenariosByName_shouldReturnMatchingScenarios() {
        // Given
        String name = "test";
        TestScenario scenario1 = new TestScenario();
        scenario1.setName("Test Scenario 1");

        TestScenario scenario2 = new TestScenario();
        scenario2.setName("Another Test Scenario");

        List<TestScenario> scenarios = Arrays.asList(scenario1, scenario2);
        when(testScenarioRepository.findByNameContainingIgnoreCase(name)).thenReturn(scenarios);

        // When
        List<TestScenario> result = testScenarioService.getTestScenariosByName(name);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void copyTestScenario_shouldCreateCopy() {
        // Given
        Long id = 1L;
        String newName = "Copied Scenario";
        String creator = "testuser";

        TestScenario original = new TestScenario();
        original.setId(id);
        original.setName("Original Scenario");
        original.setDescription("Original Description");
        original.setCategory("Category");
        original.setBusinessFlow("Business Flow");
        original.setPreconditions("Preconditions");
        original.setTestSteps("Test Steps");
        original.setExpectedResults("Expected Results");
        original.setRiskLevel("MEDIUM");
        original.setPriority(2);
        original.setEnabled(true);

        when(testScenarioRepository.findById(id)).thenReturn(Optional.of(original));
        when(testScenarioRepository.save(any(TestScenario.class))).thenAnswer(invocation -> {
            TestScenario scenario = invocation.getArgument(0);
            scenario.setId(2L);
            scenario.setCreatedAt(LocalDateTime.now());
            scenario.setUpdatedAt(LocalDateTime.now());
            return scenario;
        });

        // When
        TestScenario result = testScenarioService.copyTestScenario(id, newName, creator);

        // Then
        assertNotNull(result);
        assertEquals(2L, result.getId());
        assertEquals(newName, result.getName());
        assertEquals("Original Description", result.getDescription());
        assertEquals("Category", result.getCategory());
        assertEquals("Business Flow", result.getBusinessFlow());
        assertEquals("Preconditions", result.getPreconditions());
        assertEquals("Test Steps", result.getTestSteps());
        assertEquals("Expected Results", result.getExpectedResults());
        assertEquals("MEDIUM", result.getRiskLevel());
        assertEquals(Integer.valueOf(2), result.getPriority());
        assertTrue(result.getEnabled());
    }
}
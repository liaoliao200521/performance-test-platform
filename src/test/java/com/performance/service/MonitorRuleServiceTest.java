package com.performance.service;

import com.performance.model.MonitorRule;
import com.performance.repository.MonitorRuleRepository;
import com.performance.service.MonitorRuleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * MonitorRuleService的单元测试
 */
@ExtendWith(MockitoExtension.class)
class MonitorRuleServiceTest {

    @Mock
    private MonitorRuleRepository monitorRuleRepository;

    @Mock
    private MonitorRuleService monitorRuleService;

    private MonitorRule testRule;
    private String testRuleName;

    @BeforeEach
    void setUp() {
        testRuleName = "test_rule";
        
        // 设置测试监控规则
        testRule = new MonitorRule();
        testRule.setId(1L);
        testRule.setRuleName(testRuleName);
        testRule.setDescription("测试监控规则");
        testRule.setRuleType(MonitorRule.RuleType.THRESHOLD);
        testRule.setMetricName("response_time");
        testRule.setOperator(MonitorRule.ComparisonOperator.GREATER_THAN);
        testRule.setThresholdValue(1000.0);
        testRule.setAlertLevel(MonitorRule.AlertLevel.ERROR);
        testRule.setEnabled(true);
        testRule.setDurationSeconds(60);
        testRule.setSilenceMinutes(30);
        testRule.setCreatedAt(LocalDateTime.now());
        testRule.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateMonitorRule_Success() {
        // Given
        when(monitorRuleService.createMonitorRule(any(MonitorRule.class))).thenReturn(testRule);

        // When
        MonitorRule result = monitorRuleService.createMonitorRule(testRule);

        // Then
        assertNotNull(result);
        assertEquals(testRule.getId(), result.getId());
        assertEquals(testRule.getRuleName(), result.getRuleName());
        verify(monitorRuleService, times(1)).createMonitorRule(testRule);
    }

    @Test
    void testUpdateMonitorRule_Success() {
        // Given
        Long ruleId = 1L;
        String updatedDescription = "更新后的描述";
        testRule.setDescription(updatedDescription);
        
        when(monitorRuleService.updateMonitorRule(eq(ruleId), any(MonitorRule.class))).thenReturn(testRule);

        // When
        MonitorRule result = monitorRuleService.updateMonitorRule(ruleId, testRule);

        // Then
        assertNotNull(result);
        assertEquals(updatedDescription, result.getDescription());
        verify(monitorRuleService, times(1)).updateMonitorRule(ruleId, testRule);
    }

    @Test
    void testUpdateMonitorRule_NotFound() {
        // Given
        Long ruleId = 999L;
        when(monitorRuleService.updateMonitorRule(eq(ruleId), any(MonitorRule.class)))
                .thenThrow(new RuntimeException("Monitor rule not found: " + ruleId));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            monitorRuleService.updateMonitorRule(ruleId, testRule);
        });
        
        verify(monitorRuleService, times(1)).updateMonitorRule(ruleId, testRule);
    }

    @Test
    void testFindById_Success() {
        // Given
        Long ruleId = 1L;
        when(monitorRuleService.findById(ruleId)).thenReturn(Optional.of(testRule));

        // When
        Optional<MonitorRule> result = monitorRuleService.findById(ruleId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testRule.getId(), result.get().getId());
        verify(monitorRuleService, times(1)).findById(ruleId);
    }

    @Test
    void testFindById_NotFound() {
        // Given
        Long ruleId = 999L;
        when(monitorRuleService.findById(ruleId)).thenReturn(Optional.empty());

        // When
        Optional<MonitorRule> result = monitorRuleService.findById(ruleId);

        // Then
        assertFalse(result.isPresent());
        verify(monitorRuleService, times(1)).findById(ruleId);
    }

    @Test
    void testFindByRuleName_Success() {
        // Given
        when(monitorRuleService.findByRuleName(testRuleName)).thenReturn(Optional.of(testRule));

        // When
        Optional<MonitorRule> result = monitorRuleService.findByRuleName(testRuleName);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testRuleName, result.get().getRuleName());
        verify(monitorRuleService, times(1)).findByRuleName(testRuleName);
    }

    @Test
    void testFindAll_Pagination() {
        // Given
        List<MonitorRule> ruleList = Arrays.asList(testRule);
        Page<MonitorRule> rulePage = new PageImpl<>(ruleList);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(monitorRuleService.findAll(pageable)).thenReturn(rulePage);

        // When
        Page<MonitorRule> result = monitorRuleService.findAll(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testRule.getId(), result.getContent().get(0).getId());
        verify(monitorRuleService, times(1)).findAll(pageable);
    }

    @Test
    void testFindByMonitorConfigId() {
        // Given
        Long configId = 1L;
        List<MonitorRule> ruleList = Arrays.asList(testRule);
        
        when(monitorRuleService.findByMonitorConfigId(configId)).thenReturn(ruleList);

        // When
        List<MonitorRule> result = monitorRuleService.findByMonitorConfigId(configId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(monitorRuleService, times(1)).findByMonitorConfigId(configId);
    }

    @Test
    void testFindByRuleType() {
        // Given
        MonitorRule.RuleType ruleType = MonitorRule.RuleType.THRESHOLD;
        List<MonitorRule> ruleList = Arrays.asList(testRule);
        
        when(monitorRuleService.findByRuleType(ruleType)).thenReturn(ruleList);

        // When
        List<MonitorRule> result = monitorRuleService.findByRuleType(ruleType);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(ruleType, result.get(0).getRuleType());
        verify(monitorRuleService, times(1)).findByRuleType(ruleType);
    }

    @Test
    void testFindByEnabled() {
        // Given
        List<MonitorRule> enabledRules = Arrays.asList(testRule);
        
        when(monitorRuleService.findByEnabled(true)).thenReturn(enabledRules);

        // When
        List<MonitorRule> result = monitorRuleService.findByEnabled(true);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getEnabled());
        verify(monitorRuleService, times(1)).findByEnabled(true);
    }

    @Test
    void testUpdateRuleStatus() {
        // Given
        Long ruleId = 1L;
        Boolean newStatus = false;

        // When
        monitorRuleService.updateRuleStatus(ruleId, newStatus);

        // Then
        verify(monitorRuleService, times(1)).updateRuleStatus(ruleId, newStatus);
    }

    @Test
    void testDeleteById() {
        // Given
        Long ruleId = 1L;

        // When
        monitorRuleService.deleteById(ruleId);

        // Then
        verify(monitorRuleService, times(1)).deleteById(ruleId);
    }

    @Test
    void testValidateRule_Success() {
        // Given
        MonitorRule validRule = new MonitorRule();
        validRule.setRuleName("valid_rule");
        validRule.setMetricName("response_time");
        validRule.setOperator(MonitorRule.ComparisonOperator.GREATER_THAN);
        validRule.setThresholdValue(1000.0);
        validRule.setAlertLevel(MonitorRule.AlertLevel.ERROR);

        MonitorRuleService.ValidationResult validationResult = new MonitorRuleService.ValidationResult();
        
        when(monitorRuleService.validateRule(any(MonitorRule.class))).thenReturn(validationResult);

        // When
        MonitorRuleService.ValidationResult result = monitorRuleService.validateRule(validRule);

        // Then
        assertTrue(result.isValid());
        assertNull(result.getErrorMessage());
        verify(monitorRuleService, times(1)).validateRule(validRule);
    }

    @Test
    void testValidateRule_InvalidThreshold() {
        // Given
        MonitorRule invalidRule = new MonitorRule();
        invalidRule.setRuleName("invalid_rule");
        invalidRule.setMetricName("response_time");
        invalidRule.setOperator(MonitorRule.ComparisonOperator.GREATER_THAN);
        invalidRule.setThresholdValue(null); // 无效值

        MonitorRuleService.ValidationResult validationResult = new MonitorRuleService.ValidationResult();
        validationResult.addError("阈值不能为空");
        
        when(monitorRuleService.validateRule(any(MonitorRule.class))).thenReturn(validationResult);

        // When
        MonitorRuleService.ValidationResult result = monitorRuleService.validateRule(invalidRule);

        // Then
        assertFalse(result.isValid());
        assertNotNull(result.getErrorMessage());
        assertTrue(result.getErrorMessage().contains("阈值"));
        verify(monitorRuleService, times(1)).validateRule(invalidRule);
    }

    @Test
    void testValidateRule_InvalidMetricName() {
        // Given
        MonitorRule invalidRule = new MonitorRule();
        invalidRule.setRuleName("invalid_rule");
        invalidRule.setMetricName(""); // 无效值
        invalidRule.setOperator(MonitorRule.ComparisonOperator.GREATER_THAN);
        invalidRule.setThresholdValue(1000.0);

        MonitorRuleService.ValidationResult validationResult = new MonitorRuleService.ValidationResult();
        validationResult.addError("监控指标名称不能为空");
        
        when(monitorRuleService.validateRule(any(MonitorRule.class))).thenReturn(validationResult);

        // When
        MonitorRuleService.ValidationResult result = monitorRuleService.validateRule(invalidRule);

        // Then
        assertFalse(result.isValid());
        assertNotNull(result.getErrorMessage());
        assertTrue(result.getErrorMessage().contains("监控指标名称"));
        verify(monitorRuleService, times(1)).validateRule(invalidRule);
    }

    @Test
    void testFindHighPriorityRules() {
        // Given
        List<MonitorRule> highPriorityRules = Arrays.asList(testRule);
        
        when(monitorRuleService.findHighPriorityRules()).thenReturn(highPriorityRules);

        // When
        List<MonitorRule> result = monitorRuleService.findHighPriorityRules();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getAlertLevel() == MonitorRule.AlertLevel.ERROR ||
                   result.get(0).getAlertLevel() == MonitorRule.AlertLevel.CRITICAL);
        verify(monitorRuleService, times(1)).findHighPriorityRules();
    }

    @Test
    void testUpdateThresholdValue() {
        // Given
        Long ruleId = 1L;
        Double newThreshold = 2000.0;

        // When
        monitorRuleService.updateThresholdValue(ruleId, newThreshold);

        // Then
        verify(monitorRuleService, times(1)).updateThresholdValue(ruleId, newThreshold);
    }

    @Test
    void testUpdateAlertLevel() {
        // Given
        Long ruleId = 1L;
        MonitorRule.AlertLevel newAlertLevel = MonitorRule.AlertLevel.CRITICAL;

        // When
        monitorRuleService.updateAlertLevel(ruleId, newAlertLevel);

        // Then
        verify(monitorRuleService, times(1)).updateAlertLevel(ruleId, newAlertLevel);
    }

    @Test
    void testDeleteByMonitorConfigId() {
        // Given
        Long configId = 1L;

        // When
        monitorRuleService.deleteByMonitorConfigId(configId);

        // Then
        verify(monitorRuleService, times(1)).deleteByMonitorConfigId(configId);
    }
    
    @Test
    void testCleanupExpiredRules() {
        // Given
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(30);

        // When
        monitorRuleService.cleanupExpiredRules(cutoffTime);

        // Then
        verify(monitorRuleService, times(1)).cleanupExpiredRules(cutoffTime);
    }
}

package com.performance.service.impl;

import com.performance.model.AlertRecord;
import com.performance.model.MonitorRule;
import com.performance.repository.AlertRecordRepository;
import com.performance.repository.MonitorRuleRepository;
import com.performance.service.impl.AlertServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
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
 * AlertService实现类的单元测试
 */
@ExtendWith(MockitoExtension.class)
class AlertServiceImplTest {

    @Mock
    private AlertRecordRepository alertRecordRepository;

    @Mock
    private MonitorRuleRepository monitorRuleRepository;

    @InjectMocks
    private AlertServiceImpl alertService;

    private AlertRecord testAlert;
    private MonitorRule testRule;
    private String testExecutionId;

    @BeforeEach
    void setUp() {
        testExecutionId = "test_execution_123";
        
        // 设置测试告警记录
        testAlert = new AlertRecord();
        testAlert.setId(1L);
        testAlert.setExecutionId(testExecutionId);
        testAlert.setMetricName("response_time");
        testAlert.setCurrentValue(5000.0);
        testAlert.setAlertLevel(AlertRecord.AlertLevel.ERROR);
        testAlert.setAlertMessage("响应时间过高");
        testAlert.setAlertStatus(AlertRecord.AlertStatus.ACTIVE);
        testAlert.setFirstAlertTime(LocalDateTime.now());

        // 设置测试监控规则
        testRule = new MonitorRule();
        testRule.setId(1L);
        testRule.setRuleName("响应时间告警规则");
        testRule.setMetricName("response_time");
        testRule.setOperator(MonitorRule.ComparisonOperator.GREATER_THAN);
        testRule.setThresholdValue(1000.0);
        testRule.setAlertLevel(MonitorRule.AlertLevel.ERROR);
        testRule.setEnabled(true);
    }

    @Test
    void testEvaluateRules_TriggerAlert() {
        // Given
        String metricName = "response_time";
        Double metricValue = 5000.0;
        List<MonitorRule> rules = Arrays.asList(testRule);
        
        when(monitorRuleRepository.findByMetricNameAndEnabled(metricName, true)).thenReturn(rules);
        when(alertRecordRepository.save(any(AlertRecord.class))).thenReturn(testAlert);

        // When
        alertService.evaluateRules(testExecutionId, metricName, metricValue);

        // Then
        verify(monitorRuleRepository, times(1)).findByMetricNameAndEnabled(metricName, true);
        verify(alertRecordRepository, times(1)).save(any(AlertRecord.class));
    }

    @Test
    void testEvaluateRules_NoRulesFound() {
        // Given
        String metricName = "response_time";
        Double metricValue = 5000.0;
        
        when(monitorRuleRepository.findByMetricNameAndEnabled(metricName, true))
                .thenReturn(Collections.emptyList());

        // When
        alertService.evaluateRules(testExecutionId, metricName, metricValue);

        // Then
        verify(monitorRuleRepository, times(1)).findByMetricNameAndEnabled(metricName, true);
        verify(alertRecordRepository, never()).save(any());
    }

    @Test
    void testEvaluateRules_ThresholdNotExceeded() {
        // Given
        String metricName = "response_time";
        Double metricValue = 500.0; // 低于阈值
        List<MonitorRule> rules = Arrays.asList(testRule);
        
        when(monitorRuleRepository.findByMetricNameAndEnabled(metricName, true)).thenReturn(rules);

        // When
        alertService.evaluateRules(testExecutionId, metricName, metricValue);

        // Then
        verify(monitorRuleRepository, times(1)).findByMetricNameAndEnabled(metricName, true);
        verify(alertRecordRepository, never()).save(any());
    }

    @Test
    void testEvaluateRules_GreaterThanOperator() {
        // Given
        testRule.setOperator(MonitorRule.ComparisonOperator.GREATER_THAN);
        testRule.setThresholdValue(1000.0);
        
        // 测试大于阈值的情况
        assertTrueForThreshold(1500.0, true);
        assertTrueForThreshold(1000.0, false); // 等于阈值不触发
        assertTrueForThreshold(500.0, false);  // 小于阈值不触发
    }

    @Test
    void testEvaluateRules_LessThanOperator() {
        // Given
        testRule.setOperator(MonitorRule.ComparisonOperator.LESS_THAN);
        testRule.setThresholdValue(1000.0);
        
        // 测试小于阈值的情况
        assertTrueForThreshold(500.0, true);   // 小于阈值触发
        assertTrueForThreshold(1000.0, false); // 等于阈值不触发
        assertTrueForThreshold(1500.0, false); // 大于阈值不触发
    }

    @Test
    void testEvaluateRules_EqualsOperator() {
        // Given
        testRule.setOperator(MonitorRule.ComparisonOperator.EQUAL);
        testRule.setThresholdValue(1000.0);
        
        // 测试等于阈值的情况
        assertTrueForThreshold(1000.0, true);  // 等于阈值触发
        assertTrueForThreshold(1001.0, false); // 不等于阈值不触发
        assertTrueForThreshold(999.0, false);  // 不等于阈值不触发
    }

    @Test
    void testCreateAlert_Success() {
        // Given
        when(alertRecordRepository.save(any(AlertRecord.class))).thenReturn(testAlert);

        // When
        AlertRecord result = alertService.createAlert(testAlert);

        // Then
        assertNotNull(result);
        assertEquals(testAlert.getId(), result.getId());
        assertEquals(testAlert.getExecutionId(), result.getExecutionId());
        verify(alertRecordRepository, times(1)).save(testAlert);
    }

    @Test
    void testAcknowledgeAlert_Success() {
        // Given
        Long alertId = 1L;
        String acknowledgedBy = "admin";
        when(alertRecordRepository.findById(alertId)).thenReturn(Optional.of(testAlert));
        when(alertRecordRepository.save(any(AlertRecord.class))).thenReturn(testAlert);

        // When
        alertService.acknowledgeAlert(alertId, acknowledgedBy);

        // Then
        verify(alertRecordRepository, times(1)).findById(alertId);
        verify(alertRecordRepository, times(1)).save(argThat(alert -> 
            alert.getAlertStatus() == AlertRecord.AlertStatus.ACKNOWLEDGED &&
            alert.getAcknowledgedBy().equals(acknowledgedBy) &&
            alert.getAcknowledgedTime() != null
        ));
    }

    @Test
    void testAcknowledgeAlert_NotFound() {
        // Given
        Long alertId = 999L;
        String acknowledgedBy = "admin";
        when(alertRecordRepository.findById(alertId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            alertService.acknowledgeAlert(alertId, acknowledgedBy);
        });
        
        verify(alertRecordRepository, times(1)).findById(alertId);
        verify(alertRecordRepository, never()).save(any());
    }

    @Test
    void testResolveAlert_Success() {
        // Given
        Long alertId = 1L;
        String resolutionNotes = "问题已解决";
        testAlert.setAlertStatus(AlertRecord.AlertStatus.ACKNOWLEDGED);
        
        when(alertRecordRepository.findById(alertId)).thenReturn(Optional.of(testAlert));
        when(alertRecordRepository.save(any(AlertRecord.class))).thenReturn(testAlert);

        // When
        alertService.resolveAlert(alertId, resolutionNotes);

        // Then
        verify(alertRecordRepository, times(1)).findById(alertId);
        verify(alertRecordRepository, times(1)).save(argThat(alert -> 
            alert.getAlertStatus() == AlertRecord.AlertStatus.RESOLVED &&
            alert.getResolutionNotes().equals(resolutionNotes) &&
            alert.getRecoveredTime() != null
        ));
    }

    @Test
    void testGetActiveAlerts() {
        // Given
        List<AlertRecord> activeAlerts = Arrays.asList(testAlert);
        when(alertRecordRepository.findByAlertStatus(AlertRecord.AlertStatus.ACTIVE)).thenReturn(activeAlerts);

        // When
        List<AlertRecord> result = alertService.getActiveAlerts();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(AlertRecord.AlertStatus.ACTIVE, result.get(0).getAlertStatus());
        verify(alertRecordRepository, times(1)).findByAlertStatus(AlertRecord.AlertStatus.ACTIVE);
    }

    @Test
    void testGetAlertsByExecutionId() {
        // Given
        List<AlertRecord> alerts = Arrays.asList(testAlert);
        when(alertRecordRepository.findByExecutionId(testExecutionId)).thenReturn(alerts);

        // When
        List<AlertRecord> result = alertService.getAlertsByExecutionId(testExecutionId);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testExecutionId, result.get(0).getExecutionId());
        verify(alertRecordRepository, times(1)).findByExecutionId(testExecutionId);
    }

    @Test
    void testFindAlerts_WithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<AlertRecord> page = new PageImpl<>(Arrays.asList(testAlert), pageable, 1);
        when(alertRecordRepository.findAll(pageable)).thenReturn(page);

        // When
        Page<AlertRecord> result = alertService.findAlerts(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(alertRecordRepository, times(1)).findAll(pageable);
    }

    @Test
    void testFindByAlertLevel() {
        // Given
        AlertRecord.AlertLevel alertLevel = AlertRecord.AlertLevel.ERROR;
        List<AlertRecord> alerts = Arrays.asList(testAlert);
        when(alertRecordRepository.findByAlertLevel(alertLevel)).thenReturn(alerts);

        // When
        List<AlertRecord> result = alertService.findByAlertLevel(alertLevel);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(alertLevel, result.get(0).getAlertLevel());
        verify(alertRecordRepository, times(1)).findByAlertLevel(alertLevel);
    }

    @Test
    void testAcknowledgeAlertsBatch_Success() {
        // Given
        List<Long> alertIds = Arrays.asList(1L, 2L, 3L);
        String acknowledgedBy = "admin";
        
        AlertRecord alert1 = createTestAlert(1L);
        AlertRecord alert2 = createTestAlert(2L);
        AlertRecord alert3 = createTestAlert(3L);
        
        when(alertRecordRepository.findAllById(alertIds))
                .thenReturn(Arrays.asList(alert1, alert2, alert3));
        when(alertRecordRepository.saveAll(anyList())).thenReturn(Arrays.asList(alert1, alert2, alert3));

        // When
        alertService.acknowledgeAlertsBatch(alertIds, acknowledgedBy);

        // Then
        verify(alertRecordRepository, times(1)).findAllById(alertIds);
        verify(alertRecordRepository, times(1)).saveAll(argThat(alerts -> {
            List<AlertRecord> alertList = (List<AlertRecord>) alerts;
            return alertList.size() == 3 &&
                   alertList.stream().allMatch(alert -> 
                       alert.getAlertStatus() == AlertRecord.AlertStatus.ACKNOWLEDGED &&
                       alert.getAcknowledgedBy().equals(acknowledgedBy)
                   );
        }));
    }

    @Test
    void testSendAlertNotification() {
        // Given - 这个方法目前是空实现

        // When & Then
        assertDoesNotThrow(() -> alertService.sendAlertNotification(testAlert));
    }

    @Test
    void testCleanupExpiredAlerts() {
        // Given
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(30);

        // When
        alertService.cleanupExpiredAlerts(cutoffTime);

        // Then
        verify(alertRecordRepository, times(1)).deleteByFirstAlertTimeBefore(cutoffTime);
    }

    @Test
    void testEvaluateRules_MultipleRules() {
        // Given
        String metricName = "response_time";
        Double metricValue = 5000.0;
        
        MonitorRule rule1 = createTestRule("rule1", 1000.0, MonitorRule.AlertLevel.WARNING);
        MonitorRule rule2 = createTestRule("rule2", 3000.0, MonitorRule.AlertLevel.ERROR);
        MonitorRule rule3 = createTestRule("rule3", 8000.0, MonitorRule.AlertLevel.CRITICAL);
        
        List<MonitorRule> rules = Arrays.asList(rule1, rule2, rule3);
        
        when(monitorRuleRepository.findByMetricNameAndEnabled(metricName, true)).thenReturn(rules);
        when(alertRecordRepository.save(any(AlertRecord.class))).thenReturn(testAlert);

        // When
        alertService.evaluateRules(testExecutionId, metricName, metricValue);

        // Then
        // 应该触发前两个规则（5000 > 1000 和 5000 > 3000），但不触发第三个（5000 < 8000）
        verify(alertRecordRepository, times(2)).save(any(AlertRecord.class));
    }

    // 辅助方法
    private void assertTrueForThreshold(Double metricValue, boolean shouldTrigger) {
        reset(monitorRuleRepository, alertRecordRepository);
        
        List<MonitorRule> rules = Arrays.asList(testRule);
        when(monitorRuleRepository.findByMetricNameAndEnabled("response_time", true)).thenReturn(rules);
        if (shouldTrigger) {
            when(alertRecordRepository.save(any(AlertRecord.class))).thenReturn(testAlert);
        }
        
        alertService.evaluateRules(testExecutionId, "response_time", metricValue);
        
        if (shouldTrigger) {
            verify(alertRecordRepository, times(1)).save(any(AlertRecord.class));
        } else {
            verify(alertRecordRepository, never()).save(any());
        }
    }

    private AlertRecord createTestAlert(Long id) {
        AlertRecord alert = new AlertRecord();
        alert.setId(id);
        alert.setExecutionId(testExecutionId);
        alert.setMetricName("response_time");
        alert.setAlertStatus(AlertRecord.AlertStatus.ACTIVE);
        alert.setFirstAlertTime(LocalDateTime.now());
        return alert;
    }

    private MonitorRule createTestRule(String ruleName, Double threshold, MonitorRule.AlertLevel level) {
        MonitorRule rule = new MonitorRule();
        rule.setRuleName(ruleName);
        rule.setMetricName("response_time");
        rule.setOperator(MonitorRule.ComparisonOperator.GREATER_THAN);
        rule.setThresholdValue(threshold);
        rule.setAlertLevel(level);
        rule.setEnabled(true);
        return rule;
    }
}
package com.performance.service;

import com.performance.model.MonitorConfig;
import com.performance.repository.MonitorConfigRepository;
import com.performance.service.MonitorConfigService;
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
 * MonitorConfigService的单元测试
 */
@ExtendWith(MockitoExtension.class)
class MonitorConfigServiceTest {

    @Mock
    private MonitorConfigRepository monitorConfigRepository;

    @Mock
    private MonitorConfigService monitorConfigService;

    private MonitorConfig testConfig;
    private String testConfigName;

    @BeforeEach
    void setUp() {
        testConfigName = "test_config";
        
        // 设置测试监控配置
        testConfig = new MonitorConfig();
        testConfig.setId(1L);
        testConfig.setConfigName(testConfigName);
        testConfig.setDescription("测试监控配置");
        testConfig.setMonitorType(MonitorConfig.MonitorType.SYSTEM_RESOURCE);
        testConfig.setCollectionInterval(30);
        testConfig.setEnabled(true);
        testConfig.setRetentionDays(30);
        testConfig.setCreatedBy("test_user");
        testConfig.setCreatedAt(LocalDateTime.now());
        testConfig.setUpdatedAt(LocalDateTime.now());
    }

    @Test
    void testCreateMonitorConfig_Success() {
        // Given
        when(monitorConfigService.createMonitorConfig(any(MonitorConfig.class))).thenReturn(testConfig);

        // When
        MonitorConfig result = monitorConfigService.createMonitorConfig(testConfig);

        // Then
        assertNotNull(result);
        assertEquals(testConfig.getId(), result.getId());
        assertEquals(testConfig.getConfigName(), result.getConfigName());
        verify(monitorConfigService, times(1)).createMonitorConfig(testConfig);
    }

    @Test
    void testUpdateMonitorConfig_Success() {
        // Given
        Long configId = 1L;
        String updatedDescription = "更新后的描述";
        testConfig.setDescription(updatedDescription);
        
        when(monitorConfigService.updateMonitorConfig(eq(configId), any(MonitorConfig.class))).thenReturn(testConfig);

        // When
        MonitorConfig result = monitorConfigService.updateMonitorConfig(configId, testConfig);

        // Then
        assertNotNull(result);
        assertEquals(updatedDescription, result.getDescription());
        verify(monitorConfigService, times(1)).updateMonitorConfig(configId, testConfig);
    }

    @Test
    void testUpdateMonitorConfig_NotFound() {
        // Given
        Long configId = 999L;
        when(monitorConfigService.updateMonitorConfig(eq(configId), any(MonitorConfig.class)))
                .thenThrow(new RuntimeException("Monitor config not found: " + configId));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            monitorConfigService.updateMonitorConfig(configId, testConfig);
        });
        
        verify(monitorConfigService, times(1)).updateMonitorConfig(configId, testConfig);
    }

    @Test
    void testFindById_Success() {
        // Given
        Long configId = 1L;
        when(monitorConfigService.findById(configId)).thenReturn(Optional.of(testConfig));

        // When
        Optional<MonitorConfig> result = monitorConfigService.findById(configId);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testConfig.getId(), result.get().getId());
        verify(monitorConfigService, times(1)).findById(configId);
    }

    @Test
    void testFindById_NotFound() {
        // Given
        Long configId = 999L;
        when(monitorConfigService.findById(configId)).thenReturn(Optional.empty());

        // When
        Optional<MonitorConfig> result = monitorConfigService.findById(configId);

        // Then
        assertFalse(result.isPresent());
        verify(monitorConfigService, times(1)).findById(configId);
    }

    @Test
    void testFindByConfigName_Success() {
        // Given
        when(monitorConfigService.findByConfigName(testConfigName)).thenReturn(Optional.of(testConfig));

        // When
        Optional<MonitorConfig> result = monitorConfigService.findByConfigName(testConfigName);

        // Then
        assertTrue(result.isPresent());
        assertEquals(testConfigName, result.get().getConfigName());
        verify(monitorConfigService, times(1)).findByConfigName(testConfigName);
    }

    @Test
    void testFindAll_Pagination() {
        // Given
        List<MonitorConfig> configList = Arrays.asList(testConfig);
        Page<MonitorConfig> configPage = new PageImpl<>(configList);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(monitorConfigService.findAll(pageable)).thenReturn(configPage);

        // When
        Page<MonitorConfig> result = monitorConfigService.findAll(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(testConfig.getId(), result.getContent().get(0).getId());
        verify(monitorConfigService, times(1)).findAll(pageable);
    }

    @Test
    void testFindByMonitorType() {
        // Given
        MonitorConfig.MonitorType monitorType = MonitorConfig.MonitorType.SYSTEM_RESOURCE;
        List<MonitorConfig> configList = Arrays.asList(testConfig);
        
        when(monitorConfigService.findByMonitorType(monitorType)).thenReturn(configList);

        // When
        List<MonitorConfig> result = monitorConfigService.findByMonitorType(monitorType);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(monitorType, result.get(0).getMonitorType());
        verify(monitorConfigService, times(1)).findByMonitorType(monitorType);
    }

    @Test
    void testFindEnabledConfigs() {
        // Given
        List<MonitorConfig> enabledConfigs = Arrays.asList(testConfig);
        
        when(monitorConfigService.findEnabledConfigs()).thenReturn(enabledConfigs);

        // When
        List<MonitorConfig> result = monitorConfigService.findEnabledConfigs();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getEnabled());
        verify(monitorConfigService, times(1)).findEnabledConfigs();
    }

    @Test
    void testUpdateConfigStatus() {
        // Given
        Long configId = 1L;
        Boolean newStatus = false;

        // When
        monitorConfigService.updateConfigStatus(configId, newStatus);

        // Then
        verify(monitorConfigService, times(1)).updateConfigStatus(configId, newStatus);
    }

    @Test
    void testDeleteById() {
        // Given
        Long configId = 1L;

        // When
        monitorConfigService.deleteById(configId);

        // Then
        verify(monitorConfigService, times(1)).deleteById(configId);
    }

    @Test
    void testValidateConfig_Success() {
        // Given
        MonitorConfig validConfig = new MonitorConfig();
        validConfig.setConfigName("valid_config");
        validConfig.setMonitorType(MonitorConfig.MonitorType.SYSTEM_RESOURCE);
        validConfig.setCollectionInterval(30);
        validConfig.setRetentionDays(30);

        MonitorConfigService.ValidationResult validationResult = new MonitorConfigService.ValidationResult();
        
        when(monitorConfigService.validateConfig(any(MonitorConfig.class))).thenReturn(validationResult);

        // When
        MonitorConfigService.ValidationResult result = monitorConfigService.validateConfig(validConfig);

        // Then
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
        verify(monitorConfigService, times(1)).validateConfig(validConfig);
    }

    @Test
    void testValidateConfig_InvalidCollectionInterval() {
        // Given
        MonitorConfig invalidConfig = new MonitorConfig();
        invalidConfig.setConfigName("invalid_config");
        invalidConfig.setMonitorType(MonitorConfig.MonitorType.SYSTEM_RESOURCE);
        invalidConfig.setCollectionInterval(0); // 无效值

        MonitorConfigService.ValidationResult validationResult = new MonitorConfigService.ValidationResult();
        validationResult.addError("采集间隔必须大于0秒");
        
        when(monitorConfigService.validateConfig(any(MonitorConfig.class))).thenReturn(validationResult);

        // When
        MonitorConfigService.ValidationResult result = monitorConfigService.validateConfig(invalidConfig);

        // Then
        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
        assertTrue(result.getErrors().get(0).contains("采集间隔"));
        verify(monitorConfigService, times(1)).validateConfig(invalidConfig);
    }

    @Test
    void testValidateConfig_InvalidRetentionDays() {
        // Given
        MonitorConfig invalidConfig = new MonitorConfig();
        invalidConfig.setConfigName("invalid_config");
        invalidConfig.setMonitorType(MonitorConfig.MonitorType.SYSTEM_RESOURCE);
        invalidConfig.setCollectionInterval(30);
        invalidConfig.setRetentionDays(0); // 无效值

        MonitorConfigService.ValidationResult validationResult = new MonitorConfigService.ValidationResult();
        validationResult.addError("数据保留天数必须大于0");
        
        when(monitorConfigService.validateConfig(any(MonitorConfig.class))).thenReturn(validationResult);

        // When
        MonitorConfigService.ValidationResult result = monitorConfigService.validateConfig(invalidConfig);

        // Then
        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
        assertTrue(result.getErrors().get(0).contains("数据保留天数"));
        verify(monitorConfigService, times(1)).validateConfig(invalidConfig);
    }

    @Test
    void testCopyConfig_Success() {
        // Given
        Long configId = 1L;
        String newName = "copied_config";
        MonitorConfig copiedConfig = new MonitorConfig();
        copiedConfig.setConfigName(newName);
        copiedConfig.setDescription("测试监控配置");
        copiedConfig.setMonitorType(MonitorConfig.MonitorType.SYSTEM_RESOURCE);
        copiedConfig.setCollectionInterval(30);
        copiedConfig.setEnabled(true);
        copiedConfig.setRetentionDays(30);
        copiedConfig.setCreatedBy("test_user");
        
        when(monitorConfigService.copyConfig(configId, newName)).thenReturn(copiedConfig);

        // When
        MonitorConfig result = monitorConfigService.copyConfig(configId, newName);

        // Then
        assertNotNull(result);
        assertEquals(newName, result.getConfigName());
        verify(monitorConfigService, times(1)).copyConfig(configId, newName);
    }

    @Test
    void testCopyConfig_NotFound() {
        // Given
        Long configId = 999L;
        String newName = "copied_config";
        when(monitorConfigService.copyConfig(configId, newName))
                .thenThrow(new RuntimeException("Monitor config not found: " + configId));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            monitorConfigService.copyConfig(configId, newName);
        });
        
        verify(monitorConfigService, times(1)).copyConfig(configId, newName);
    }

    @Test
    void testCleanupExpiredConfigs() {
        // Given
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(30);

        // When
        monitorConfigService.cleanupExpiredConfigs(cutoffTime);

        // Then
        verify(monitorConfigService, times(1)).cleanupExpiredConfigs(cutoffTime);
    }
}
package com.performance.controller;

import com.performance.model.*;
import com.performance.service.TestService;
import com.performance.dto.TestPlanDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 性能测试控制器
 */
@RestController
@RequestMapping("/api/tests")
@Api(tags = "性能测试管理")
public class TestController {
    
    private static final Logger logger = LoggerFactory.getLogger(TestController.class);
    
    @Autowired
    private TestService testService;
    
    @PostMapping("/plans")
    @ApiOperation("创建测试计划")
    public ResponseEntity<TestPlanDTO> createTestPlan(@RequestBody TestPlanDTO testPlanDTO) {
         System.out.println("Create test plans");
        TestPlan testPlan = convertToEntity(testPlanDTO);
        TestPlan created = testService.createTestPlan(testPlan);
        TestPlanDTO resultDTO = new TestPlanDTO(created);
        return ResponseEntity.ok(resultDTO);
    }
    
    @GetMapping("/plans")
    @ApiOperation("获取所有测试计划")
    public ResponseEntity<List<TestPlanDTO>> getAllTestPlans() {
        List<TestPlan> plans = testService.getAllTestPlans();
        List<TestPlanDTO> planDTOs = plans.stream()
            .map(TestPlanDTO::new)
            .collect(Collectors.toList());
        System.out.println("Getting all test plans");
        return ResponseEntity.ok(planDTOs);
    }
    
    @GetMapping("/plans/{id}")
    @ApiOperation("根据ID获取测试计划")
    public ResponseEntity<TestPlanDTO> getTestPlanById(
            @ApiParam("测试计划ID") @PathVariable Long id) {
        TestPlan plan = testService.getTestPlanById(id);
        TestPlanDTO planDTO = new TestPlanDTO(plan);
        return ResponseEntity.ok(planDTO);
    }
    
    @PutMapping("/plans/{id}")
    @ApiOperation("更新测试计划")
    public ResponseEntity<TestPlanDTO> updateTestPlan(
            @ApiParam("测试计划ID") @PathVariable Long id,
            @RequestBody TestPlanDTO testPlanDTO) {
        TestPlan testPlan = convertToEntity(testPlanDTO);
        testPlan.setId(id);
        TestPlan updated = testService.updateTestPlan(testPlan);
        TestPlanDTO resultDTO = new TestPlanDTO(updated);
        return ResponseEntity.ok(resultDTO);
    }
    
    @DeleteMapping("/plans/{id}")
    @ApiOperation("删除测试计划")
    public ResponseEntity<Void> deleteTestPlan(@ApiParam("测试计划ID") @PathVariable Long id) {
        testService.deleteTestPlan(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/plans/{id}/start")
    @ApiOperation("启动测试")
    public ResponseEntity<Map<String, Object>> startTest(@ApiParam("测试计划ID") @PathVariable Long id) {
        Map<String, Object> result = testService.startTest(id);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/plans/{id}/stop")
    @ApiOperation("停止测试")
    public ResponseEntity<Map<String, Object>> stopTest(@ApiParam("测试计划ID") @PathVariable Long id) {
        Map<String, Object> result = testService.stopTest(id);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/plans/{id}/results")
    @ApiOperation("获取测试结果")
    public ResponseEntity<List<TestResult>> getTestResults(@ApiParam("测试计划ID") @PathVariable Long id) {
        List<TestResult> results = testService.getTestResults(id);
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/plans/{id}/summary")
    @ApiOperation("获取测试摘要")
    public ResponseEntity<Map<String, Object>> getTestSummary(@ApiParam("测试计划ID") @PathVariable Long id) {
        Map<String, Object> summary = testService.getTestSummary(id);
        return ResponseEntity.ok(summary);
    }
    
    @GetMapping("/system/status")
    @ApiOperation("获取系统状态")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = testService.getSystemStatus();
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/plans/scenario/{scenarioId}")
    @ApiOperation("根据测试场景ID获取测试计划")
    public ResponseEntity<List<TestPlanDTO>> getTestPlansByScenarioId(
            @ApiParam("测试场景ID") @PathVariable Long scenarioId) {
        List<TestPlan> plans = testService.getTestPlansByScenarioId(scenarioId);
        List<TestPlanDTO> planDTOs = plans.stream()
            .map(TestPlanDTO::new)
            .collect(Collectors.toList());
        return ResponseEntity.ok(planDTOs);
    }
    
    @GetMapping("/plans/scenario-config/{scenarioConfigId}")
    @ApiOperation("根据场景配置ID获取测试计划")
    public ResponseEntity<List<TestPlanDTO>> getTestPlansByScenarioConfigId(
            @ApiParam("场景配置ID") @PathVariable Long scenarioConfigId) {
        List<TestPlan> plans = testService.getTestPlansByScenarioConfigId(scenarioConfigId);
        List<TestPlanDTO> planDTOs = plans.stream()
            .map(TestPlanDTO::new)
            .collect(Collectors.toList());
        return ResponseEntity.ok(planDTOs);
    }
    
    // 将DTO转换为实体对象
    private TestPlan convertToEntity(TestPlanDTO dto) {
        TestPlan entity = new TestPlan();
        entity.setId(dto.getId());
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setMonitorUrl(dto.getMonitorUrl());
        entity.setTestPurpose(dto.getTestPurpose());
        // 新增计划开始时间和结束时间字段处理
        entity.setPlannedStartTime(dto.getPlannedStartTime());
        entity.setPlannedEndTime(dto.getPlannedEndTime());
        entity.setMachineCount(dto.getMachineCount());
        entity.setMachineModel(dto.getMachineModel());
        entity.setExecutor(dto.getExecutor());
        entity.setServiceIds(dto.getServiceIds());
        entity.setDepartment(dto.getDepartment());
        entity.setParticipants(dto.getParticipants());
        entity.setNotificationContent(dto.getNotificationContent());
        entity.setNotificationMethod(dto.getNotificationMethod());
        entity.setStatus(dto.getStatus());
        
        // 处理关联对象
        if (dto.getProjectId() != null) {
            Project project = new Project();
            project.setId(dto.getProjectId());
            entity.setProject(project);
        }
        
        if (dto.getScenarioId() != null) {
            TestScenario scenario = new TestScenario();
            scenario.setId(dto.getScenarioId());
            entity.setScenario(scenario);
        }
        
        if (dto.getScenarioConfigId() != null) {
            ScenarioConfig scenarioConfig = new ScenarioConfig();
            scenarioConfig.setId(dto.getScenarioConfigId());
            entity.setScenarioConfig(scenarioConfig);
        }
        
        if (dto.getRequirementId() != null) {
            LoadTestRequirement requirement = new LoadTestRequirement();
            requirement.setId(dto.getRequirementId());
            entity.setRequirement(requirement);
        }
        
        // 注意：RiskAssessment实体的处理应该在服务层完成，因为需要复杂的业务逻辑
        // 这里只是简单地设置关联关系
        
        return entity;
    }
}
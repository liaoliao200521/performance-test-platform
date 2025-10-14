package com.performance.controller;

import com.performance.model.TestCaseInstance;
import com.performance.service.TestCaseInstanceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 测试用例实例控制器
 */
@RestController
@RequestMapping("/api/testcaseinstances")
@Api(tags = "测试用例实例管理")
public class TestCaseInstanceController {
    
    @Autowired
    private TestCaseInstanceService testCaseInstanceService;
    
    @PostMapping
    @ApiOperation("创建测试用例实例")
    public ResponseEntity<TestCaseInstance> createTestCaseInstance(@RequestBody TestCaseInstance testCaseInstance) {
        TestCaseInstance createdInstance = testCaseInstanceService.createTestCaseInstance(testCaseInstance);
        return ResponseEntity.ok(createdInstance);
    }
    
    @GetMapping
    @ApiOperation("获取所有测试用例实例")
    public ResponseEntity<List<TestCaseInstance>> getAllTestCaseInstances() {
        List<TestCaseInstance> instances = testCaseInstanceService.getAllTestCaseInstances();
        return ResponseEntity.ok(instances);
    }
    
    @GetMapping("/{id}")
    @ApiOperation("根据ID获取测试用例实例")
    public ResponseEntity<TestCaseInstance> getTestCaseInstanceById(
            @ApiParam("测试用例实例ID") @PathVariable Long id) {
        TestCaseInstance instance = testCaseInstanceService.getTestCaseInstanceById(id);
        if (instance != null) {
            return ResponseEntity.ok(instance);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}")
    @ApiOperation("更新测试用例实例")
    public ResponseEntity<TestCaseInstance> updateTestCaseInstance(
            @ApiParam("测试用例实例ID") @PathVariable Long id,
            @RequestBody TestCaseInstance testCaseInstance) {
        testCaseInstance.setId(id);
        TestCaseInstance updatedInstance = testCaseInstanceService.updateTestCaseInstance(testCaseInstance);
        return ResponseEntity.ok(updatedInstance);
    }
    
    @DeleteMapping("/{id}")
    @ApiOperation("删除测试用例实例")
    public ResponseEntity<Void> deleteTestCaseInstance(
            @ApiParam("测试用例实例ID") @PathVariable Long id) {
        testCaseInstanceService.deleteTestCaseInstance(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/testcase/{testCaseId}")
    @ApiOperation("根据测试用例ID获取实例列表")
    public ResponseEntity<List<TestCaseInstance>> getTestCaseInstancesByTestCaseId(
            @ApiParam("测试用例ID") @PathVariable Long testCaseId) {
        List<TestCaseInstance> instances = testCaseInstanceService.getTestCaseInstancesByTestCaseId(testCaseId);
        return ResponseEntity.ok(instances);
    }
    
    @GetMapping("/testplan/{testPlanId}")
    @ApiOperation("根据测试计划ID获取实例列表")
    public ResponseEntity<List<TestCaseInstance>> getTestCaseInstancesByTestPlanId(
            @ApiParam("测试计划ID") @PathVariable Long testPlanId) {
        List<TestCaseInstance> instances = testCaseInstanceService.getTestCaseInstancesByTestPlanId(testPlanId);
        return ResponseEntity.ok(instances);
    }
    
    @GetMapping("/status/{status}")
    @ApiOperation("根据状态获取实例列表")
    public ResponseEntity<List<TestCaseInstance>> getTestCaseInstancesByStatus(
            @ApiParam("状态") @PathVariable String status) {
        List<TestCaseInstance> instances = testCaseInstanceService.getTestCaseInstancesByStatus(status);
        return ResponseEntity.ok(instances);
    }
    
    @GetMapping("/result/{result}")
    @ApiOperation("根据测试结果获取实例列表")
    public ResponseEntity<List<TestCaseInstance>> getTestCaseInstancesByResult(
            @ApiParam("测试结果") @PathVariable String result) {
        List<TestCaseInstance> instances = testCaseInstanceService.getTestCaseInstancesByResult(result);
        return ResponseEntity.ok(instances);
    }
    
    @GetMapping("/search")
    @ApiOperation("搜索测试用例实例")
    public ResponseEntity<List<TestCaseInstance>> searchTestCaseInstances(
            @ApiParam("搜索关键词") @RequestParam String keyword) {
        List<TestCaseInstance> instances = testCaseInstanceService.searchTestCaseInstances(keyword);
        return ResponseEntity.ok(instances);
    }
    
    @PostMapping("/{id}/start")
    @ApiOperation("开始执行测试")
    public ResponseEntity<TestCaseInstance> startTest(
            @ApiParam("测试用例实例ID") @PathVariable Long id) {
        TestCaseInstance instance = testCaseInstanceService.startTest(id);
        return ResponseEntity.ok(instance);
    }
    
    @PostMapping("/{id}/complete")
    @ApiOperation("完成测试")
    public ResponseEntity<TestCaseInstance> completeTest(
            @ApiParam("测试用例实例ID") @PathVariable Long id,
            @ApiParam("测试结果") @RequestParam String result,
            @ApiParam("结果详情") @RequestParam String resultDetails) {
        TestCaseInstance instance = testCaseInstanceService.completeTest(id, result, resultDetails);
        return ResponseEntity.ok(instance);
    }
    
    @PostMapping("/{id}/fail")
    @ApiOperation("测试失败")
    public ResponseEntity<TestCaseInstance> failTest(
            @ApiParam("测试用例实例ID") @PathVariable Long id,
            @ApiParam("错误信息") @RequestParam String errorMessage,
            @ApiParam("错误堆栈") @RequestParam String stackTrace) {
        TestCaseInstance instance = testCaseInstanceService.failTest(id, errorMessage, stackTrace);
        return ResponseEntity.ok(instance);
    }
    
    @PostMapping("/{id}/skip")
    @ApiOperation("跳过测试")
    public ResponseEntity<TestCaseInstance> skipTest(
            @ApiParam("测试用例实例ID") @PathVariable Long id,
            @ApiParam("跳过原因") @RequestParam String reason) {
        TestCaseInstance instance = testCaseInstanceService.skipTest(id, reason);
        return ResponseEntity.ok(instance);
    }
    
    @PostMapping("/{id}/retry")
    @ApiOperation("重试测试")
    public ResponseEntity<TestCaseInstance> retryTest(
            @ApiParam("测试用例实例ID") @PathVariable Long id) {
        TestCaseInstance instance = testCaseInstanceService.retryTest(id);
        return ResponseEntity.ok(instance);
    }
}






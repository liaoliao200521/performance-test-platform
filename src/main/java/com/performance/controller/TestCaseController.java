package com.performance.controller;

import com.performance.model.TestCase;
import com.performance.model.TestCaseResult;
import com.performance.service.TestCaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 测试用例控制器
 */
@RestController
@RequestMapping("/api/testcases")
@Api(tags = "测试用例管理")
public class TestCaseController {
    
    @Autowired
    private TestCaseService testCaseService;
    
    @PostMapping
    @ApiOperation("创建测试用例")
    public ResponseEntity<TestCase> createTestCase(@RequestBody TestCase testCase) {
        TestCase created = testCaseService.createTestCase(testCase);
        return ResponseEntity.ok(created);
    }
    
    @GetMapping
    @ApiOperation("获取所有测试用例")
    public ResponseEntity<List<TestCase>> getAllTestCases() {
        List<TestCase> testCases = testCaseService.getAllTestCases();
        return ResponseEntity.ok(testCases);
    }
    
    @GetMapping("/{id}")
    @ApiOperation("根据ID获取测试用例")
    public ResponseEntity<TestCase> getTestCaseById(
            @ApiParam("测试用例ID") @PathVariable Long id) {
        TestCase testCase = testCaseService.getTestCaseById(id);
        return ResponseEntity.ok(testCase);
    }
    
    @GetMapping("/testplan/{testPlanId}")
    @ApiOperation("根据测试计划ID获取测试用例")
    public ResponseEntity<List<TestCase>> getTestCasesByTestPlanId(
            @ApiParam("测试计划ID") @PathVariable Long testPlanId) {
        List<TestCase> testCases = testCaseService.getTestCasesByTestPlanId(testPlanId);
        return ResponseEntity.ok(testCases);
    }
    
    @GetMapping("/category/{category}")
    @ApiOperation("根据分类获取测试用例")
    public ResponseEntity<List<TestCase>> getTestCasesByCategory(
            @ApiParam("分类名称") @PathVariable String category) {
        List<TestCase> testCases = testCaseService.getTestCasesByCategory(category);
        return ResponseEntity.ok(testCases);
    }
    
    @GetMapping("/tag/{tag}")
    @ApiOperation("根据标签获取测试用例")
    public ResponseEntity<List<TestCase>> getTestCasesByTag(
            @ApiParam("标签名称") @PathVariable String tag) {
        List<TestCase> testCases = testCaseService.getTestCasesByTag(tag);
        return ResponseEntity.ok(testCases);
    }
    
    @PutMapping("/{id}")
    @ApiOperation("更新测试用例")
    public ResponseEntity<TestCase> updateTestCase(
            @ApiParam("测试用例ID") @PathVariable Long id,
            @RequestBody TestCase testCase) {
        testCase.setId(id);
        TestCase updated = testCaseService.updateTestCase(testCase);
        return ResponseEntity.ok(updated);
    }
    
    @DeleteMapping("/{id}")
    @ApiOperation("删除测试用例")
    public ResponseEntity<Void> deleteTestCase(
            @ApiParam("测试用例ID") @PathVariable Long id) {
        testCaseService.deleteTestCase(id);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/toggle")
    @ApiOperation("启用/禁用测试用例")
    public ResponseEntity<TestCase> toggleTestCaseStatus(
            @ApiParam("测试用例ID") @PathVariable Long id) {
        TestCase toggled = testCaseService.toggleTestCaseStatus(id);
        return ResponseEntity.ok(toggled);
    }
    
    @PostMapping("/{id}/execute")
    @ApiOperation("执行单个测试用例")
    public ResponseEntity<TestCaseResult> executeTestCase(
            @ApiParam("测试用例ID") @PathVariable Long id) {
        TestCaseResult result = testCaseService.executeTestCase(id);
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/execute/batch")
    @ApiOperation("批量执行测试用例")
    public ResponseEntity<List<TestCaseResult>> executeTestCases(
            @RequestBody List<Long> ids) {
        List<TestCaseResult> results = testCaseService.executeTestCases(ids);
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/{id}/results")
    @ApiOperation("获取测试用例执行结果")
    public ResponseEntity<List<TestCaseResult>> getTestCaseResults(
            @ApiParam("测试用例ID") @PathVariable Long id) {
        List<TestCaseResult> results = testCaseService.getTestCaseResults(id);
        return ResponseEntity.ok(results);
    }
    
    @GetMapping("/{id}/statistics")
    @ApiOperation("获取测试用例统计信息")
    public ResponseEntity<Map<String, Object>> getTestCaseStatistics(
            @ApiParam("测试用例ID") @PathVariable Long id) {
        Map<String, Object> stats = testCaseService.getTestCaseStatistics(id);
        return ResponseEntity.ok(stats);
    }
    
    @PostMapping("/import")
    @ApiOperation("导入测试用例")
    public ResponseEntity<List<TestCase>> importTestCases(
            @RequestParam String content,
            @RequestParam(defaultValue = "json") String format) {
        List<TestCase> imported = testCaseService.importTestCases(content, format);
        return ResponseEntity.ok(imported);
    }
    
    @PostMapping("/export")
    @ApiOperation("导出测试用例")
    public ResponseEntity<String> exportTestCases(
            @RequestBody List<Long> ids,
            @RequestParam(defaultValue = "json") String format) {
        String exported = testCaseService.exportTestCases(ids, format);
        return ResponseEntity.ok(exported);
    }
    
    @PostMapping("/{id}/copy")
    @ApiOperation("复制测试用例")
    public ResponseEntity<TestCase> copyTestCase(
            @ApiParam("测试用例ID") @PathVariable Long id,
            @RequestParam String newName) {
        TestCase copied = testCaseService.copyTestCase(id, newName);
        return ResponseEntity.ok(copied);
    }
    
    @PutMapping("/{id}/move")
    @ApiOperation("移动测试用例到其他测试计划")
    public ResponseEntity<TestCase> moveTestCase(
            @ApiParam("测试用例ID") @PathVariable Long id,
            @RequestParam Long targetTestPlanId) {
        TestCase moved = testCaseService.moveTestCase(id, targetTestPlanId);
        return ResponseEntity.ok(moved);
    }
}






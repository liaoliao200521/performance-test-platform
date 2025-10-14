package com.performance.controller;

import com.performance.model.TestSuite;
import com.performance.service.TestSuiteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 测试用例集控制器
 */
@RestController
@RequestMapping("/api/testsuites")
@Api(tags = "测试用例集管理")
public class TestSuiteController {
    
    @Autowired
    private TestSuiteService testSuiteService;
    
    @PostMapping
    @ApiOperation("创建测试用例集")
    public ResponseEntity<TestSuite> createTestSuite(@RequestBody TestSuite testSuite) {
        TestSuite createdTestSuite = testSuiteService.createTestSuite(testSuite);
        return ResponseEntity.ok(createdTestSuite);
    }
    
    @GetMapping
    @ApiOperation("获取所有测试用例集")
    public ResponseEntity<List<TestSuite>> getAllTestSuites() {
        List<TestSuite> testSuites = testSuiteService.getAllTestSuites();
        return ResponseEntity.ok(testSuites);
    }
    
    @GetMapping("/{id}")
    @ApiOperation("根据ID获取测试用例集")
    public ResponseEntity<TestSuite> getTestSuiteById(
            @ApiParam("测试用例集ID") @PathVariable Long id) {
        TestSuite testSuite = testSuiteService.getTestSuiteById(id);
        if (testSuite != null) {
            return ResponseEntity.ok(testSuite);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}")
    @ApiOperation("更新测试用例集")
    public ResponseEntity<TestSuite> updateTestSuite(
            @ApiParam("测试用例集ID") @PathVariable Long id,
            @RequestBody TestSuite testSuite) {
        testSuite.setId(id);
        TestSuite updatedTestSuite = testSuiteService.updateTestSuite(testSuite);
        return ResponseEntity.ok(updatedTestSuite);
    }
    
    @DeleteMapping("/{id}")
    @ApiOperation("删除测试用例集")
    public ResponseEntity<Void> deleteTestSuite(
            @ApiParam("测试用例集ID") @PathVariable Long id) {
        testSuiteService.deleteTestSuite(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/project/{projectId}")
    @ApiOperation("根据项目ID获取测试用例集")
    public ResponseEntity<List<TestSuite>> getTestSuitesByProjectId(
            @ApiParam("项目ID") @PathVariable Long projectId) {
        List<TestSuite> testSuites = testSuiteService.getTestSuitesByProjectId(projectId);
        return ResponseEntity.ok(testSuites);
    }
    
    @GetMapping("/owner/{owner}")
    @ApiOperation("根据负责人获取测试用例集")
    public ResponseEntity<List<TestSuite>> getTestSuitesByOwner(
            @ApiParam("负责人") @PathVariable String owner) {
        List<TestSuite> testSuites = testSuiteService.getTestSuitesByOwner(owner);
        return ResponseEntity.ok(testSuites);
    }
    
    @GetMapping("/service/{service}")
    @ApiOperation("根据服务获取测试用例集")
    public ResponseEntity<List<TestSuite>> getTestSuitesByService(
            @ApiParam("服务名称") @PathVariable String service) {
        List<TestSuite> testSuites = testSuiteService.getTestSuitesByCategory(service);
        return ResponseEntity.ok(testSuites);
    }
    
    @GetMapping("/search")
    @ApiOperation("搜索测试用例集")
    public ResponseEntity<List<TestSuite>> searchTestSuites(
            @ApiParam("搜索关键词") @RequestParam String keyword) {
        List<TestSuite> testSuites = testSuiteService.searchTestSuites(keyword);
        return ResponseEntity.ok(testSuites);
    }
    
    @PutMapping("/{id}/toggle")
    @ApiOperation("启用/禁用测试用例集")
    public ResponseEntity<TestSuite> toggleTestSuiteStatus(
            @ApiParam("测试用例集ID") @PathVariable Long id,
            @ApiParam("是否启用") @RequestParam boolean enabled) {
        TestSuite testSuite = testSuiteService.toggleTestSuiteStatus(id, enabled);
        return ResponseEntity.ok(testSuite);
    }
}






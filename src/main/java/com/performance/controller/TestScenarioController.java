package com.performance.controller;

import com.performance.model.TestScenario;
import com.performance.service.TestScenarioService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;

/**
 * 测试场景控制器
 * 提供测试场景管理的RESTful API
 */
@Api(tags = "测试场景管理")
@RestController
@RequestMapping("/api/test-scenarios")
@CrossOrigin(origins = "*")
public class TestScenarioController {
    
    private static final Logger logger = LoggerFactory.getLogger(TestScenarioController.class);
    
    @Autowired
    private TestScenarioService testScenarioService;
    
    /**
     * 创建测试场景
     */
    @ApiOperation("创建测试场景")
    @PostMapping
    public ResponseEntity<?> createTestScenario(@Valid @RequestBody TestScenario testScenario) {
        try {
            logger.info("Creating test scenario: {}", testScenario.getName());
            TestScenario createdScenario = testScenarioService.createTestScenario(testScenario);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdScenario);
        } catch (IllegalArgumentException e) {
            logger.error("Create test scenario failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("创建失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Create test scenario error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("创建场景时发生错误");
        }
    }
    
    /**
     * 根据ID获取测试场景
     */
    @ApiOperation("根据ID获取测试场景")
    @GetMapping("/{id}")
    public ResponseEntity<?> getTestScenarioById(
            @ApiParam("测试场景ID") @PathVariable Long id) {
        try {
            logger.debug("Fetching test scenario by ID: {}", id);
            Optional<TestScenario> scenario = testScenarioService.getTestScenarioById(id);
            if (scenario.isPresent()) {
                return ResponseEntity.ok(scenario.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Get test scenario by ID error: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取场景时发生错误");
        }
    }
    
    /**
     * 获取所有测试场景
     */
    @ApiOperation("获取所有测试场景")
    @GetMapping
    public ResponseEntity<List<TestScenario>> getAllTestScenarios() {
        try {
            logger.debug("Fetching all test scenarios");
            List<TestScenario> scenarios = testScenarioService.getAllTestScenarios();
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Get all test scenarios error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 分页获取测试场景
     */
    @ApiOperation("分页获取测试场景")
    @GetMapping("/page")
    public ResponseEntity<Page<TestScenario>> getTestScenarios(
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size,
            @ApiParam("排序字段") @RequestParam(defaultValue = "id") String sortBy,
            @ApiParam("排序方向") @RequestParam(defaultValue = "ASC") String direction) {
        try {
            logger.debug("Fetching test scenarios with pagination - page: {}, size: {}", page, size);
            Sort sort = direction.equalsIgnoreCase("DESC") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<TestScenario> scenarios = testScenarioService.getTestScenarios(pageable);
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Get test scenarios with pagination error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 更新测试场景
     */
    @ApiOperation("更新测试场景")
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTestScenario(
            @ApiParam("测试场景ID") @PathVariable Long id,
            @Valid @RequestBody TestScenario testScenario) {
        try {
            logger.info("Updating test scenario: {}", id);
            TestScenario updatedScenario = testScenarioService.updateTestScenario(id, testScenario);
            return ResponseEntity.ok(updatedScenario);
        } catch (IllegalArgumentException e) {
            logger.error("Update test scenario failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("更新失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Update test scenario error: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新场景时发生错误");
        }
    }
    
    /**
     * 删除测试场景
     */
    @ApiOperation("删除测试场景")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTestScenario(
            @ApiParam("测试场景ID") @PathVariable Long id) {
        try {
            logger.info("Deleting test scenario: {}", id);
            testScenarioService.deleteTestScenario(id);
            return ResponseEntity.ok().body("测试场景删除成功");
        } catch (IllegalArgumentException e) {
            logger.error("Delete test scenario failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("删除失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Delete test scenario error: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("删除场景时发生错误");
        }
    }
    
    /**
     * 根据场景名称查找测试场景
     */
    @ApiOperation("根据场景名称查找测试场景")
    @GetMapping("/search/name")
    public ResponseEntity<List<TestScenario>> getTestScenariosByName(
            @ApiParam("场景名称") @RequestParam String name) {
        try {
            logger.debug("Searching test scenarios by name: {}", name);
            List<TestScenario> scenarios = testScenarioService.getTestScenariosByName(name);
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Search test scenarios by name error: {}", name, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 根据项目ID查找测试场景
     */
    @ApiOperation("根据项目ID查找测试场景")
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TestScenario>> getTestScenariosByProjectId(
            @ApiParam("项目ID") @PathVariable Long projectId) {
        try {
            logger.debug("Fetching test scenarios by project ID: {}", projectId);
            List<TestScenario> scenarios = testScenarioService.getTestScenariosByProjectId(projectId);
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Get test scenarios by project ID error: {}", projectId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 根据项目ID分页查找测试场景
     */
    @ApiOperation("根据项目ID分页查找测试场景")
    @GetMapping("/project/{projectId}/page")
    public ResponseEntity<Page<TestScenario>> getTestScenariosByProjectId(
            @ApiParam("项目ID") @PathVariable Long projectId,
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        try {
            logger.debug("Fetching test scenarios by project ID: {} with pagination", projectId);
            Pageable pageable = PageRequest.of(page, size);
            Page<TestScenario> scenarios = testScenarioService.getTestScenariosByProjectId(projectId, pageable);
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Get test scenarios by project ID with pagination error: {}", projectId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 根据分类查找测试场景
     */
    @ApiOperation("根据分类查找测试场景")
    @GetMapping("/category/{category}")
    public ResponseEntity<List<TestScenario>> getTestScenariosByCategory(
            @ApiParam("分类") @PathVariable String category) {
        try {
            logger.debug("Fetching test scenarios by category: {}", category);
            List<TestScenario> scenarios = testScenarioService.getTestScenariosByCategory(category);
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Get test scenarios by category error: {}", category, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 根据风险等级查找测试场景
     */
    @ApiOperation("根据风险等级查找测试场景")
    @GetMapping("/risk-level/{riskLevel}")
    public ResponseEntity<List<TestScenario>> getTestScenariosByRiskLevel(
            @ApiParam("风险等级") @PathVariable String riskLevel) {
        try {
            logger.debug("Fetching test scenarios by risk level: {}", riskLevel);
            List<TestScenario> scenarios = testScenarioService.getTestScenariosByRiskLevel(riskLevel);
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Get test scenarios by risk level error: {}", riskLevel, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 根据优先级查找测试场景
     */
    @ApiOperation("根据优先级查找测试场景")
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<TestScenario>> getTestScenariosByPriority(
            @ApiParam("优先级") @PathVariable Integer priority) {
        try {
            logger.debug("Fetching test scenarios by priority: {}", priority);
            List<TestScenario> scenarios = testScenarioService.getTestScenariosByPriority(priority);
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Get test scenarios by priority error: {}", priority, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 获取启用的测试场景
     */
    @ApiOperation("获取启用的测试场景")
    @GetMapping("/enabled")
    public ResponseEntity<List<TestScenario>> getEnabledTestScenarios() {
        try {
            logger.debug("Fetching enabled test scenarios");
            List<TestScenario> scenarios = testScenarioService.getEnabledTestScenarios();
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Get enabled test scenarios error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 根据多个条件查询测试场景
     */
    @ApiOperation("根据多个条件查询测试场景")
    @GetMapping("/search")
    public ResponseEntity<Page<TestScenario>> searchTestScenarios(
            @ApiParam("项目ID") @RequestParam(required = false) Long projectId,
            @ApiParam("分类") @RequestParam(required = false) String category,
            @ApiParam("风险等级") @RequestParam(required = false) String riskLevel,
            @ApiParam("是否启用") @RequestParam(required = false) Boolean enabled,
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        try {
            logger.debug("Searching test scenarios with conditions");
            Pageable pageable = PageRequest.of(page, size);
            Page<TestScenario> scenarios = testScenarioService.searchTestScenarios(projectId, category, riskLevel, enabled, pageable);
            return ResponseEntity.ok(scenarios);
        } catch (Exception e) {
            logger.error("Search test scenarios error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * 复制测试场景
     */
    @ApiOperation("复制测试场景")
    @PostMapping("/{id}/copy")
    public ResponseEntity<?> copyTestScenario(
            @ApiParam("测试场景ID") @PathVariable Long id,
            @ApiParam("新场景名称") @RequestParam String newName,
            @ApiParam("创建人") @RequestParam String creator) {
        try {
            logger.info("Copying test scenario: {}", id);
            TestScenario copiedScenario = testScenarioService.copyTestScenario(id, newName, creator);
            return ResponseEntity.status(HttpStatus.CREATED).body(copiedScenario);
        } catch (IllegalArgumentException e) {
            logger.error("Copy test scenario failed: {}", e.getMessage());
            return ResponseEntity.badRequest().body("复制失败: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Copy test scenario error: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("复制场景时发生错误");
        }
    }
    
    /**
     * 获取测试场景统计信息
     */
    @ApiOperation("获取测试场景统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<?> getTestScenarioStatistics() {
        try {
            logger.info("Fetching test scenario statistics");
            Object statistics = testScenarioService.getTestScenarioStatistics(null);
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            logger.error("Get test scenario statistics error", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取统计信息时发生错误");
        }
    }
}
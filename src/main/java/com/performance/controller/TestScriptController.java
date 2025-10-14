package com.performance.controller;

import com.performance.model.TestScript;
import com.performance.model.TestScript.ScriptStatus;
import com.performance.model.TestScript.ScriptType;
import com.performance.model.ScriptVersion;
import com.performance.model.LoadTestEngine;
import com.performance.service.TestScriptService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 测试脚本管理Controller
 */
@Api(tags = "脚本管理")
@RestController
@RequestMapping("/api/scripts")
@CrossOrigin(origins = "*")
public class TestScriptController {
    
    private static final Logger logger = LoggerFactory.getLogger(TestScriptController.class);
    
    @Autowired
    private TestScriptService scriptService;
    
    @ApiOperation("创建脚本")
    @PostMapping
    public ResponseEntity<TestScript> createScript(@Valid @RequestBody TestScript script) {
        try {
            TestScript created = scriptService.createScript(script);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            logger.error("创建脚本失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("基于模板创建脚本")
    @PostMapping("/from-template/{templateId}")
    public ResponseEntity<TestScript> createScriptFromTemplate(
            @PathVariable Long templateId, 
            @Valid @RequestBody TestScript script) {
        try {
            TestScript created = scriptService.createScriptFromTemplate(templateId, script);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("上传脚本文件")
    @PostMapping("/upload")
    public ResponseEntity<TestScript> uploadScript(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name,
            @RequestParam("creator") String creator,
            @RequestParam(value = "projectId", required = false) Long projectId,
            @RequestParam(value = "description", required = false) String description) {
        try {
            TestScript script = new TestScript();
            script.setName(name);
            script.setCreator(creator);
            script.setDescription(description);
            if (projectId != null) {
                // TODO: 设置project对象
            }
            
            TestScript created = scriptService.uploadScript(file, script);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            logger.error("上传脚本失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("更新脚本")
    @PutMapping("/{id}")
    public ResponseEntity<TestScript> updateScript(@PathVariable Long id, @Valid @RequestBody TestScript script) {
        try {
            TestScript updated = scriptService.updateScript(id, script);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("删除脚本")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScript(@PathVariable Long id) {
        try {
            scriptService.deleteScript(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("查询脚本")
    @GetMapping("/{id}")
    public ResponseEntity<TestScript> getScriptById(@PathVariable Long id) {
        Optional<TestScript> script = scriptService.findById(id);
        return script.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("根据脚本编号查询")
    @GetMapping("/code/{scriptCode}")
    public ResponseEntity<TestScript> getScriptByCode(@PathVariable String scriptCode) {
        Optional<TestScript> script = scriptService.findByScriptCode(scriptCode);
        return script.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有脚本")
    @GetMapping
    public ResponseEntity<Page<TestScript>> getAllScripts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TestScript> scripts = scriptService.findAll(pageable);
        return ResponseEntity.ok(scripts);
    }
    
    @ApiOperation("根据项目查询脚本")
    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<TestScript>> getScriptsByProject(@PathVariable Long projectId) {
        List<TestScript> scripts = scriptService.findByProjectId(projectId);
        return ResponseEntity.ok(scripts);
    }
    
    @ApiOperation("根据状态查询脚本")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TestScript>> getScriptsByStatus(@PathVariable ScriptStatus status) {
        List<TestScript> scripts = scriptService.findByStatus(status);
        return ResponseEntity.ok(scripts);
    }
    
    @ApiOperation("根据类型查询脚本")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<TestScript>> getScriptsByType(@PathVariable ScriptType type) {
        List<TestScript> scripts = scriptService.findByType(type);
        return ResponseEntity.ok(scripts);
    }
    
    @ApiOperation("多条件查询脚本")
    @GetMapping("/search")
    public ResponseEntity<Page<TestScript>> searchScripts(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) ScriptStatus status,
            @RequestParam(required = false) ScriptType type,
            @RequestParam(required = false) String creator,
            @RequestParam(required = false) String maintainer,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LoadTestEngine loadTestEngine,
            @RequestParam(required = false) Boolean isTemplate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<TestScript> scripts = scriptService.findByConditions(
                projectId, status, type, creator, maintainer, category, loadTestEngine, isTemplate, pageable);
        return ResponseEntity.ok(scripts);
    }
    
    @ApiOperation("关键词搜索脚本")
    @GetMapping("/search/keyword")
    public ResponseEntity<Page<TestScript>> searchByKeyword(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<TestScript> scripts = scriptService.searchByKeyword(keyword, pageable);
        return ResponseEntity.ok(scripts);
    }
    
    @ApiOperation("查询模板脚本")
    @GetMapping("/templates")
    public ResponseEntity<List<TestScript>> getTemplateScripts() {
        List<TestScript> templates = scriptService.findTemplateScripts();
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("查询最常用脚本")
    @GetMapping("/most-used")
    public ResponseEntity<Page<TestScript>> getMostUsedScripts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<TestScript> scripts = scriptService.findMostUsedScripts(pageable);
        return ResponseEntity.ok(scripts);
    }
    
    @ApiOperation("验证脚本")
    @PostMapping("/{id}/validate")
    public ResponseEntity<TestScript> validateScript(@PathVariable Long id) {
        try {
            TestScript script = scriptService.validateScript(id);
            return ResponseEntity.ok(script);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("发布脚本")
    @PostMapping("/{id}/publish")
    public ResponseEntity<TestScript> publishScript(@PathVariable Long id) {
        try {
            TestScript script = scriptService.publishScript(id);
            return ResponseEntity.ok(script);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("废弃脚本")
    @PostMapping("/{id}/deprecate")
    public ResponseEntity<TestScript> deprecateScript(@PathVariable Long id, @RequestParam String reason) {
        try {
            TestScript script = scriptService.deprecateScript(id, reason);
            return ResponseEntity.ok(script);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("复制脚本")
    @PostMapping("/{id}/copy")
    public ResponseEntity<TestScript> copyScript(@PathVariable Long id, @RequestParam String newName) {
        try {
            TestScript script = scriptService.copyScript(id, newName);
            return ResponseEntity.ok(script);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取脚本内容")
    @GetMapping("/{id}/content")
    public ResponseEntity<Map<String, String>> getScriptContent(@PathVariable Long id) {
        try {
            String content = scriptService.getScriptContent(id);
            return ResponseEntity.ok(Map.of("content", content));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("更新脚本内容")
    @PutMapping("/{id}/content")
    public ResponseEntity<TestScript> updateScriptContent(@PathVariable Long id, @RequestBody Map<String, String> request) {
        try {
            String content = request.get("content");
            TestScript script = scriptService.updateScriptContent(id, content);
            return ResponseEntity.ok(script);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("创建脚本版本")
    @PostMapping("/{id}/versions")
    public ResponseEntity<ScriptVersion> createVersion(
            @PathVariable Long id,
            @RequestParam String version,
            @RequestParam(required = false) String changeLog) {
        try {
            ScriptVersion scriptVersion = scriptService.createVersion(id, version, changeLog);
            return ResponseEntity.status(HttpStatus.CREATED).body(scriptVersion);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取脚本版本历史")
    @GetMapping("/{id}/versions")
    public ResponseEntity<List<ScriptVersion>> getVersionHistory(@PathVariable Long id) {
        try {
            List<ScriptVersion> versions = scriptService.getVersionHistory(id);
            return ResponseEntity.ok(versions);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("生成脚本编号")
    @GetMapping("/generate-code")
    public ResponseEntity<Map<String, String>> generateScriptCode(
            @RequestParam(required = false) Long projectId,
            @RequestParam ScriptType type) {
        String code = scriptService.generateScriptCode(projectId, type);
        return ResponseEntity.ok(Map.of("scriptCode", code));
    }
    
    @ApiOperation("获取脚本统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getScriptStatistics() {
        Map<String, Object> statistics = scriptService.getScriptStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("批量更新脚本状态")
    @PostMapping("/batch/update-status")
    public ResponseEntity<List<TestScript>> batchUpdateStatus(
            @RequestBody List<Long> ids,
            @RequestParam ScriptStatus status) {
        try {
            List<TestScript> scripts = scriptService.batchUpdateStatus(ids, status);
            return ResponseEntity.ok(scripts);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("批量删除脚本")
    @DeleteMapping("/batch")
    public ResponseEntity<Void> batchDeleteScripts(@RequestBody List<Long> ids) {
        try {
            scriptService.batchDeleteScripts(ids);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
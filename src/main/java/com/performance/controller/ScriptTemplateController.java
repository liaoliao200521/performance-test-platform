package com.performance.controller;

import com.performance.model.ScriptTemplate;
import com.performance.model.ScriptTemplate.TemplateStatus;
import com.performance.model.TestScript.ScriptType;
import com.performance.service.ScriptTemplateService;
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

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 脚本模板管理Controller
 */
@Api(tags = "脚本模板管理")
@RestController
@RequestMapping("/api/script-templates")
@CrossOrigin(origins = "*")
public class ScriptTemplateController {
    
    private static final Logger logger = LoggerFactory.getLogger(ScriptTemplateController.class);
    
    @Autowired
    private ScriptTemplateService templateService;
    
    @ApiOperation("创建模板")
    @PostMapping
    public ResponseEntity<ScriptTemplate> createTemplate(@Valid @RequestBody ScriptTemplate template) {
        try {
            ScriptTemplate created = templateService.createTemplate(template);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            logger.error("创建模板失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新模板")
    @PutMapping("/{id}")
    public ResponseEntity<ScriptTemplate> updateTemplate(@PathVariable Long id, @Valid @RequestBody ScriptTemplate template) {
        try {
            ScriptTemplate updated = templateService.updateTemplate(id, template);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("删除模板")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        try {
            templateService.deleteTemplate(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("查询模板")
    @GetMapping("/{id}")
    public ResponseEntity<ScriptTemplate> getTemplateById(@PathVariable Long id) {
        Optional<ScriptTemplate> template = templateService.findById(id);
        return template.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("根据模板编号查询")
    @GetMapping("/code/{templateCode}")
    public ResponseEntity<ScriptTemplate> getTemplateByCode(@PathVariable String templateCode) {
        Optional<ScriptTemplate> template = templateService.findByTemplateCode(templateCode);
        return template.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
    
    @ApiOperation("分页查询所有模板")
    @GetMapping
    public ResponseEntity<Page<ScriptTemplate>> getAllTemplates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ScriptTemplate> templates = templateService.findAll(pageable);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据状态查询模板")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ScriptTemplate>> getTemplatesByStatus(@PathVariable TemplateStatus status) {
        List<ScriptTemplate> templates = templateService.findByStatus(status);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据类型查询模板")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<ScriptTemplate>> getTemplatesByType(@PathVariable ScriptType type) {
        List<ScriptTemplate> templates = templateService.findByType(type);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("查询公开模板")
    @GetMapping("/public")
    public ResponseEntity<List<ScriptTemplate>> getPublicTemplates(
            @RequestParam(defaultValue = "ACTIVE") TemplateStatus status) {
        List<ScriptTemplate> templates = templateService.findPublicTemplates(status);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("查询系统内置模板")
    @GetMapping("/system")
    public ResponseEntity<List<ScriptTemplate>> getSystemTemplates() {
        List<ScriptTemplate> templates = templateService.findSystemTemplates();
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("多条件查询模板")
    @GetMapping("/search")
    public ResponseEntity<Page<ScriptTemplate>> searchTemplates(
            @RequestParam(required = false) ScriptType type,
            @RequestParam(required = false) TemplateStatus status,
            @RequestParam(required = false) String creator,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isPublic,
            @RequestParam(required = false) Boolean isSystem,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ScriptTemplate> templates = templateService.findByConditions(
                type, status, creator, category, isPublic, isSystem, pageable);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("关键词搜索模板")
    @GetMapping("/search/keyword")
    public ResponseEntity<Page<ScriptTemplate>> searchByKeyword(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "false") boolean includePrivate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<ScriptTemplate> templates = templateService.searchByKeyword(keyword, includePrivate, pageable);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("查询最常用模板")
    @GetMapping("/most-used")
    public ResponseEntity<Page<ScriptTemplate>> getMostUsedTemplates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ScriptTemplate> templates = templateService.findMostUsedTemplates(pageable);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("激活模板")
    @PostMapping("/{id}/activate")
    public ResponseEntity<ScriptTemplate> activateTemplate(@PathVariable Long id) {
        try {
            ScriptTemplate template = templateService.activateTemplate(id);
            return ResponseEntity.ok(template);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("停用模板")
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<ScriptTemplate> deactivateTemplate(@PathVariable Long id) {
        try {
            ScriptTemplate template = templateService.deactivateTemplate(id);
            return ResponseEntity.ok(template);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("废弃模板")
    @PostMapping("/{id}/deprecate")
    public ResponseEntity<ScriptTemplate> deprecateTemplate(@PathVariable Long id, @RequestParam String reason) {
        try {
            ScriptTemplate template = templateService.deprecateTemplate(id, reason);
            return ResponseEntity.ok(template);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("复制模板")
    @PostMapping("/{id}/copy")
    public ResponseEntity<ScriptTemplate> copyTemplate(@PathVariable Long id, @RequestParam String newName) {
        try {
            ScriptTemplate template = templateService.copyTemplate(id, newName);
            return ResponseEntity.ok(template);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("更新模板内容")
    @PutMapping("/{id}/content")
    public ResponseEntity<ScriptTemplate> updateTemplateContent(
            @PathVariable Long id, 
            @RequestBody Map<String, String> request) {
        try {
            String content = request.get("content");
            ScriptTemplate template = templateService.updateTemplateContent(id, content);
            return ResponseEntity.ok(template);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("记录模板使用")
    @PostMapping("/{id}/usage")
    public ResponseEntity<ScriptTemplate> recordUsage(@PathVariable Long id) {
        try {
            ScriptTemplate template = templateService.recordUsage(id);
            return ResponseEntity.ok(template);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("更新排序顺序")
    @PutMapping("/{id}/sort-order")
    public ResponseEntity<ScriptTemplate> updateSortOrder(@PathVariable Long id, @RequestParam Integer sortOrder) {
        try {
            ScriptTemplate template = templateService.updateSortOrder(id, sortOrder);
            return ResponseEntity.ok(template);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("生成模板编号")
    @GetMapping("/generate-code")
    public ResponseEntity<Map<String, String>> generateTemplateCode(@RequestParam ScriptType type) {
        String code = templateService.generateTemplateCode(type);
        return ResponseEntity.ok(Map.of("templateCode", code));
    }
    
    @ApiOperation("获取模板统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getTemplateStatistics() {
        Map<String, Object> statistics = templateService.getTemplateStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("批量更新模板状态")
    @PostMapping("/batch/update-status")
    public ResponseEntity<List<ScriptTemplate>> batchUpdateStatus(
            @RequestBody List<Long> ids,
            @RequestParam TemplateStatus status) {
        try {
            List<ScriptTemplate> templates = templateService.batchUpdateStatus(ids, status);
            return ResponseEntity.ok(templates);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @ApiOperation("批量删除模板")
    @DeleteMapping("/batch")
    public ResponseEntity<Void> batchDeleteTemplates(@RequestBody List<Long> ids) {
        try {
            templateService.batchDeleteTemplates(ids);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
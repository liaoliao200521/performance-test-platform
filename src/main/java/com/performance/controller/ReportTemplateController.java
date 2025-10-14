package com.performance.controller;

import com.performance.report.ReportTemplate;
import com.performance.service.ReportTemplateService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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

/**
 * 报告模板Controller
 * 提供报告模板的API接口
 */
@Api(tags = "报告模板管理")
@RestController
@RequestMapping("/api/report-templates")
@CrossOrigin(origins = "*")
public class ReportTemplateController {
    
    private static final Logger logger = LoggerFactory.getLogger(ReportTemplateController.class);
    
    @Autowired
    private ReportTemplateService templateService;
    
    @ApiOperation("保存报告模板")
    @PostMapping
    public ResponseEntity<ReportTemplate> saveTemplate(@Valid @RequestBody ReportTemplate template) {
        try {
            ReportTemplate saved = templateService.saveTemplate(template);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("保存报告模板失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据模板ID查找模板")
    @GetMapping("/{id}")
    public ResponseEntity<ReportTemplate> getTemplateById(@PathVariable Long id) {
        try {
            ReportTemplate template = templateService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Template not found with ID: " + id));
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            logger.error("查找模板失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("分页查询所有模板")
    @GetMapping
    public ResponseEntity<Page<ReportTemplate>> getAllTemplates(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ReportTemplate> templates = templateService.findAll(pageable);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据模板名称查找模板")
    @GetMapping("/name/{templateName}")
    public ResponseEntity<List<ReportTemplate>> getTemplatesByName(@PathVariable String templateName) {
        List<ReportTemplate> templates = templateService.findByTemplateName(templateName);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据模板类型查找模板")
    @GetMapping("/type/{templateType}")
    public ResponseEntity<List<ReportTemplate>> getTemplatesByType(@PathVariable String templateType) {
        List<ReportTemplate> templates = templateService.findByTemplateType(templateType);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据是否为默认模板查找模板")
    @GetMapping("/default/{isDefault}")
    public ResponseEntity<List<ReportTemplate>> getTemplatesByIsDefault(@PathVariable Boolean isDefault) {
        List<ReportTemplate> templates = templateService.findByIsDefault(isDefault);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据创建时间范围查找模板")
    @GetMapping("/date-range")
    public ResponseEntity<List<ReportTemplate>> getTemplatesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<ReportTemplate> templates = templateService.findByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据模板名称模糊查找模板")
    @GetMapping("/search")
    public ResponseEntity<Page<ReportTemplate>> searchTemplates(
            @RequestParam String templateName,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ReportTemplate> templates = templateService.findByTemplateNameContaining(templateName, pageable);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据创建者查找模板")
    @GetMapping("/created-by/{createdBy}")
    public ResponseEntity<List<ReportTemplate>> getTemplatesByCreatedBy(@PathVariable String createdBy) {
        List<ReportTemplate> templates = templateService.findByCreatedBy(createdBy);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("根据模板类型查找默认模板")
    @GetMapping("/default/type/{templateType}")
    public ResponseEntity<ReportTemplate> getDefaultByTemplateType(@PathVariable String templateType) {
        try {
            ReportTemplate template = templateService.findDefaultByTemplateType(templateType)
                    .orElseThrow(() -> new RuntimeException("Default template not found for type: " + templateType));
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            logger.error("查找默认模板失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("根据模板类型分页查找模板")
    @GetMapping("/type/{templateType}/page")
    public ResponseEntity<Page<ReportTemplate>> getTemplatesByTypePage(
            @PathVariable String templateType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ReportTemplate> templates = templateService.findByTemplateType(templateType, pageable);
        return ResponseEntity.ok(templates);
    }
    
    @ApiOperation("设置默认模板")
    @PostMapping("/{id}/default")
    public ResponseEntity<ReportTemplate> setAsDefault(@PathVariable Long id) {
        try {
            ReportTemplate template = templateService.setAsDefault(id);
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            logger.error("设置默认模板失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("取消默认模板")
    @DeleteMapping("/{id}/default")
    public ResponseEntity<ReportTemplate> unsetAsDefault(@PathVariable Long id) {
        try {
            ReportTemplate template = templateService.unsetAsDefault(id);
            return ResponseEntity.ok(template);
        } catch (Exception e) {
            logger.error("取消默认模板失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("删除模板")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        try {
            templateService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除模板失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据创建者删除模板")
    @DeleteMapping("/created-by/{createdBy}")
    public ResponseEntity<Void> deleteTemplatesByCreatedBy(@PathVariable String createdBy) {
        try {
            templateService.deleteByCreatedBy(createdBy);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("根据创建者删除模板失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取模板统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<ReportTemplateService.TemplateStatistics> getTemplateStatistics() {
        ReportTemplateService.TemplateStatistics statistics = templateService.getTemplateStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取指定时间范围内的模板数量")
    @GetMapping("/count/date-range")
    public ResponseEntity<Long> countTemplatesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        long count = templateService.countByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定类型的模板数量")
    @GetMapping("/count/type/{templateType}")
    public ResponseEntity<Long> countTemplatesByType(@PathVariable String templateType) {
        long count = templateService.countByTemplateType(templateType);
        return ResponseEntity.ok(count);
    }
}
package com.performance.controller;

import com.performance.report.ExperienceRepository;
import com.performance.service.ExperienceRepositoryService;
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
 * 经验沉淀Controller
 * 提供经验沉淀的API接口
 */
@Api(tags = "经验沉淀管理")
@RestController
@RequestMapping("/api/experiences")
@CrossOrigin(origins = "*")
public class ExperienceRepositoryController {
    
    private static final Logger logger = LoggerFactory.getLogger(ExperienceRepositoryController.class);
    
    @Autowired
    private ExperienceRepositoryService experienceService;
    
    @ApiOperation("保存经验沉淀")
    @PostMapping
    public ResponseEntity<ExperienceRepository> saveExperience(@Valid @RequestBody ExperienceRepository experience) {
        try {
            ExperienceRepository saved = experienceService.saveExperience(experience);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("保存经验沉淀失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("根据ID查找经验")
    @GetMapping("/{id}")
    public ResponseEntity<ExperienceRepository> getExperienceById(@PathVariable Long id) {
        try {
            ExperienceRepository experience = experienceService.findById(id);
            return ResponseEntity.ok(experience);
        } catch (Exception e) {
            logger.error("查找经验失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    @ApiOperation("分页查询所有经验")
    @GetMapping
    public ResponseEntity<Page<ExperienceRepository>> getAllExperiences(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ExperienceRepository> experiences = experienceService.findAll(pageable);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("根据标题查找经验")
    @GetMapping("/title/{title}")
    public ResponseEntity<List<ExperienceRepository>> getExperiencesByTitle(@PathVariable String title) {
        List<ExperienceRepository> experiences = experienceService.findByTitle(title);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("根据分类查找经验")
    @GetMapping("/category/{category}")
    public ResponseEntity<List<ExperienceRepository>> getExperiencesByCategory(@PathVariable String category) {
        List<ExperienceRepository> experiences = experienceService.findByCategory(category);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("根据是否公开查找经验")
    @GetMapping("/public/{isPublic}")
    public ResponseEntity<List<ExperienceRepository>> getExperiencesByIsPublic(@PathVariable Boolean isPublic) {
        List<ExperienceRepository> experiences = experienceService.findByIsPublic(isPublic);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("根据重要性等级查找经验")
    @GetMapping("/importance/{level}")
    public ResponseEntity<List<ExperienceRepository>> getExperiencesByImportanceLevel(@PathVariable Integer level) {
        List<ExperienceRepository> experiences = experienceService.findByImportanceLevel(level);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("根据创建时间范围查找经验")
    @GetMapping("/date-range")
    public ResponseEntity<List<ExperienceRepository>> getExperiencesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<ExperienceRepository> experiences = experienceService.findByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("根据标题模糊查找经验")
    @GetMapping("/search")
    public ResponseEntity<Page<ExperienceRepository>> searchExperiences(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ExperienceRepository> experiences = experienceService.findByTitleContaining(title, pageable);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("根据创建者查找经验")
    @GetMapping("/created-by/{createdBy}")
    public ResponseEntity<List<ExperienceRepository>> getExperiencesByCreatedBy(@PathVariable String createdBy) {
        List<ExperienceRepository> experiences = experienceService.findByCreatedBy(createdBy);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("根据分类和是否公开查找经验")
    @GetMapping("/category/{category}/public/{isPublic}")
    public ResponseEntity<List<ExperienceRepository>> getExperiencesByCategoryAndIsPublic(
            @PathVariable String category, @PathVariable Boolean isPublic) {
        List<ExperienceRepository> experiences = experienceService.findByCategoryAndIsPublic(category, isPublic);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("查找公开的经验")
    @GetMapping("/public")
    public ResponseEntity<List<ExperienceRepository>> getPublicExperiences() {
        List<ExperienceRepository> experiences = experienceService.findPublicExperiences();
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("查找高重要性的经验")
    @GetMapping("/high-importance")
    public ResponseEntity<List<ExperienceRepository>> getHighImportanceExperiences(@RequestParam Integer minLevel) {
        List<ExperienceRepository> experiences = experienceService.findHighImportanceExperiences(minLevel);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("查找高频使用的经验")
    @GetMapping("/high-frequency")
    public ResponseEntity<List<ExperienceRepository>> getHighFrequencyExperiences(@RequestParam Integer minFrequency) {
        List<ExperienceRepository> experiences = experienceService.findHighFrequencyExperiences(minFrequency);
        return ResponseEntity.ok(experiences);
    }
    
    @ApiOperation("增加使用频率")
    @PostMapping("/{id}/usage")
    public ResponseEntity<ExperienceRepository> incrementUsageFrequency(@PathVariable Long id) {
        try {
            ExperienceRepository experience = experienceService.incrementUsageFrequency(id);
            return ResponseEntity.ok(experience);
        } catch (Exception e) {
            logger.error("增加使用频率失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("设置重要性等级")
    @PutMapping("/{id}/importance")
    public ResponseEntity<ExperienceRepository> setImportanceLevel(
            @PathVariable Long id,
            @RequestParam Integer level) {
        try {
            ExperienceRepository experience = experienceService.setImportanceLevel(id, level);
            return ResponseEntity.ok(experience);
        } catch (Exception e) {
            logger.error("设置重要性等级失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("设置是否公开")
    @PutMapping("/{id}/public")
    public ResponseEntity<ExperienceRepository> setIsPublic(
            @PathVariable Long id,
            @RequestParam Boolean isPublic) {
        try {
            ExperienceRepository experience = experienceService.setIsPublic(id, isPublic);
            return ResponseEntity.ok(experience);
        } catch (Exception e) {
            logger.error("设置是否公开失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("删除经验")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExperience(@PathVariable Long id) {
        try {
            experienceService.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("删除经验失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @ApiOperation("获取经验统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<ExperienceRepositoryService.ExperienceStatistics> getExperienceStatistics() {
        ExperienceRepositoryService.ExperienceStatistics statistics = experienceService.getExperienceStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @ApiOperation("获取指定时间范围内的经验数量")
    @GetMapping("/count/date-range")
    public ResponseEntity<Long> countExperiencesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        long count = experienceService.countByCreatedAtBetween(startTime, endTime);
        return ResponseEntity.ok(count);
    }
    
    @ApiOperation("获取指定分类的经验数量")
    @GetMapping("/count/category/{category}")
    public ResponseEntity<Long> countExperiencesByCategory(@PathVariable String category) {
        long count = experienceService.countByCategory(category);
        return ResponseEntity.ok(count);
    }
}
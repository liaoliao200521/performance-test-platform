package com.performance.controller;

import com.performance.model.Project;
import com.performance.service.ProjectService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 项目控制器
 */
@RestController
@RequestMapping("/api/projects")
@Api(tags = "项目管理")
public class ProjectController {
    
    @Autowired
    private ProjectService projectService;
    
    @PostMapping
    @ApiOperation("创建项目")
    public ResponseEntity<Project> createProject(@RequestBody Project project) {
        Project createdProject = projectService.createProject(project);
        return ResponseEntity.ok(createdProject);
    }
    
    @GetMapping
    @ApiOperation("获取所有项目")
    public ResponseEntity<List<Project>> getAllProjects() {
        List<Project> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }
    
    @GetMapping("/{id}")
    @ApiOperation("根据ID获取项目")
    public ResponseEntity<Project> getProjectById(
            @ApiParam("项目ID") @PathVariable Long id) {
        Optional<Project> projectOpt = projectService.getProjectById(id);
        if (projectOpt.isPresent()) {
            return ResponseEntity.ok(projectOpt.get());
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/name/{name}")
    @ApiOperation("根据名称获取项目")
    public ResponseEntity<Project> getProjectByName(
            @ApiParam("项目名称") @PathVariable String name) {
        Optional<Project> projectOpt = projectService.getProjectByName(name);
        if (projectOpt.isPresent()) {
            return ResponseEntity.ok(projectOpt.get());
        }
        return ResponseEntity.notFound().build();
    }
    
    @PutMapping("/{id}")
    @ApiOperation("更新项目")
    public ResponseEntity<Project> updateProject(
            @ApiParam("项目ID") @PathVariable Long id,
            @RequestBody Project project) {
        Project updatedProject = projectService.updateProject(id, project);
        return ResponseEntity.ok(updatedProject);
    }
    
    @DeleteMapping("/{id}")
    @ApiOperation("删除项目")
    public ResponseEntity<Void> deleteProject(
            @ApiParam("项目ID") @PathVariable Long id) {
        projectService.deleteProject(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/status/{status}")
    @ApiOperation("根据状态获取项目")
    public ResponseEntity<List<Project>> getProjectsByStatus(
            @ApiParam("项目状态") @PathVariable String status) {
        List<Project> projects = projectService.getProjectsByStatus(status);
        return ResponseEntity.ok(projects);
    }
    
    @GetMapping("/owner/{owner}")
    @ApiOperation("根据负责人获取项目")
    public ResponseEntity<List<Project>> getProjectsByOwner(
            @ApiParam("负责人") @PathVariable String owner) {
        List<Project> projects = projectService.getProjectsByOwner(owner);
        return ResponseEntity.ok(projects);
    }
    
    @GetMapping("/search")
    @ApiOperation("搜索项目")
    public ResponseEntity<Page<Project>> searchProjects(
            @ApiParam("搜索关键词") @RequestParam String keyword,
            @ApiParam("页码") @RequestParam(defaultValue = "0") int page,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Project> projects = projectService.searchProjects(keyword, pageable);
        return ResponseEntity.ok(projects);
    }
    
    @GetMapping("/statistics")
    @ApiOperation("获取项目统计信息")
    public ResponseEntity<Object> getProjectStatistics() {
        Object statistics = projectService.getProjectStatistics();
        return ResponseEntity.ok(statistics);
    }
}
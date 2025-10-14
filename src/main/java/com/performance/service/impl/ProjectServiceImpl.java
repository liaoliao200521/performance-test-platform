package com.performance.service.impl;

import com.performance.model.Project;
import com.performance.repository.ProjectRepository;
import com.performance.service.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 项目服务实现类
 */
@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProjectServiceImpl.class);
    
    @Autowired
    private ProjectRepository projectRepository;
    
    @Override
    public Project createProject(Project project) {
        logger.info("Creating project: {}", project.getName());
        
        // 设置默认值
        if (project.getStatus() == null || project.getStatus().trim().isEmpty()) {
            project.setStatus("ACTIVE");
        }
        
        // 设置时间戳
        project.setCreatedAt(LocalDateTime.now());
        project.setUpdatedAt(LocalDateTime.now());
        
        // 保存项目
        Project savedProject = projectRepository.save(project);
        logger.info("Project created successfully with ID: {}", savedProject.getId());
        
        return savedProject;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Project> getAllProjects() {
        logger.debug("Fetching all projects");
        return projectRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Project> getProjects(Pageable pageable) {
        logger.debug("Fetching projects with pagination");
        return projectRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Project> getProjectById(Long id) {
        logger.debug("Fetching project by ID: {}", id);
        return projectRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Project> getProjectByName(String name) {
        logger.debug("Fetching project by name: {}", name);
        return projectRepository.findByName(name);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<Project> getProjectByCode(String code) {
        logger.debug("Fetching project by code: {}", code);
        return projectRepository.findByCode(code);
    }
    
    @Override
    public Project updateProject(Long id, Project project) {
        logger.info("Updating project with ID: {}", id);
        
        // 验证项目存在
        Optional<Project> existingOpt = projectRepository.findById(id);
        if (!existingOpt.isPresent()) {
            throw new IllegalArgumentException("项目不存在: " + id);
        }
        
        Project existing = existingOpt.get();
        
        // 更新字段
        existing.setName(project.getName());
        existing.setDescription(project.getDescription());
        existing.setCode(project.getCode());
        existing.setOwner(project.getOwner());
        existing.setTeam(project.getTeam());
        existing.setStatus(project.getStatus());
        existing.setVersion(project.getVersion());
        existing.setRepository(project.getRepository());
        existing.setDocumentation(project.getDocumentation());
        
        // 更新时间戳
        existing.setUpdatedAt(LocalDateTime.now());
        
        // 保存更新
        Project updatedProject = projectRepository.save(existing);
        logger.info("Project updated successfully with ID: {}", updatedProject.getId());
        
        return updatedProject;
    }
    
    @Override
    public void deleteProject(Long id) {
        logger.info("Deleting project with ID: {}", id);
        
        // 验证项目存在
        if (!projectRepository.existsById(id)) {
            throw new IllegalArgumentException("项目不存在: " + id);
        }
        
        // 删除项目
        projectRepository.deleteById(id);
        logger.info("Project deleted successfully with ID: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsByStatus(String status) {
        logger.debug("Fetching projects by status: {}", status);
        return projectRepository.findByStatus(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsByOwner(String owner) {
        logger.debug("Fetching projects by owner: {}", owner);
        return projectRepository.findByOwner(owner);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Project> getProjectsByTeam(String team) {
        logger.debug("Fetching projects by team: {}", team);
        return projectRepository.findByTeam(team);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Project> searchProjects(String keyword, Pageable pageable) {
        logger.debug("Searching projects with keyword: {}", keyword);
        if (keyword == null || keyword.trim().isEmpty()) {
            return projectRepository.findAll(pageable);
        }
        return projectRepository.searchByKeyword(keyword, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getProjectStatistics() {
        logger.debug("Fetching project statistics");
        
        // 获取项目总数
        long totalProjects = projectRepository.count();
        
        // 获取按状态统计的数据
        List<Object[]> statusStats = projectRepository.countByStatusGrouped();
        
        // 构造返回结果
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProjects", totalProjects);
        stats.put("statusStats", statusStats);
        
        return stats;
    }
}
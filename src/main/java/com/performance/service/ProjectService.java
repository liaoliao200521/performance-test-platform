package com.performance.service;

import com.performance.model.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * 项目服务接口
 */
public interface ProjectService {
    
    /**
     * 创建项目
     */
    Project createProject(Project project);
    
    /**
     * 获取所有项目
     */
    List<Project> getAllProjects();
    
    /**
     * 分页获取项目
     */
    Page<Project> getProjects(Pageable pageable);
    
    /**
     * 根据ID获取项目
     */
    Optional<Project> getProjectById(Long id);
    
    /**
     * 根据名称获取项目
     */
    Optional<Project> getProjectByName(String name);
    
    /**
     * 根据项目代码获取项目
     */
    Optional<Project> getProjectByCode(String code);
    
    /**
     * 更新项目
     */
    Project updateProject(Long id, Project project);
    
    /**
     * 删除项目
     */
    void deleteProject(Long id);
    
    /**
     * 根据状态获取项目
     */
    List<Project> getProjectsByStatus(String status);
    
    /**
     * 根据负责人获取项目
     */
    List<Project> getProjectsByOwner(String owner);
    
    /**
     * 根据团队获取项目
     */
    List<Project> getProjectsByTeam(String team);
    
    /**
     * 分页搜索项目
     */
    Page<Project> searchProjects(String keyword, Pageable pageable);
    
    /**
     * 获取项目统计信息
     */
    Object getProjectStatistics();
}
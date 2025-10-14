package com.performance.repository;

import com.performance.model.Project;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 项目Repository接口
 * 提供项目的数据访问功能
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    /**
     * 根据项目名称查找项目
     */
    Optional<Project> findByName(String name);
    
    /**
     * 根据项目代码查找项目
     */
    Optional<Project> findByCode(String code);
    
    /**
     * 根据项目状态查找项目列表
     */
    List<Project> findByStatus(String status);
    
    /**
     * 根据负责人查找项目列表
     */
    List<Project> findByOwner(String owner);
    
    /**
     * 根据团队查找项目列表
     */
    List<Project> findByTeam(String team);
    
    /**
     * 根据版本查找项目列表
     */
    List<Project> findByVersion(String version);
    
    /**
     * 根据关键词搜索项目（名称、描述、代码）
     */
    @Query("SELECT p FROM Project p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Project> searchByKeyword(@Param("keyword") String keyword);
    
    /**
     * 根据关键词分页搜索项目（名称、描述、代码）
     */
    @Query("SELECT p FROM Project p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.code) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Project> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 统计指定状态的项目数量
     */
    long countByStatus(String status);
    
    /**
     * 按状态分组统计项目数量
     */
    @Query("SELECT p.status, COUNT(p) FROM Project p GROUP BY p.status")
    List<Object[]> countByStatusGrouped();
}
package com.performance.repository;

import com.performance.model.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 权限仓库接口
 * 提供权限数据访问操作
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {
    
    /**
     * 根据名称查找权限
     */
    Permission findByName(String name);
}
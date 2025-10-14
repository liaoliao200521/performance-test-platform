package com.performance.repository;

import com.performance.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * 角色仓库接口
 * 提供角色数据访问操作
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * 根据名称查找角色
     */
    Role findByName(String name);
}
package com.performance.config;

import com.performance.model.Role;
import com.performance.model.User;
import com.performance.repository.RoleRepository;
import com.performance.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Optional;

/**
 * 数据初始化类
 * 在应用启动时初始化必要的数据，如默认角色和管理员用户
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("Initializing default data...");
        
        // 创建默认角色
        createDefaultRoles();
        
        // 创建默认管理员用户
        createDefaultAdminUser();
        
        logger.info("Default data initialization completed.");
    }
    
    private void createDefaultRoles() {
        // 检查是否已存在ADMIN角色
        Role existingAdminRole = roleRepository.findByName("ADMIN");
        if (existingAdminRole == null) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("系统管理员角色");
            roleRepository.save(adminRole);
            logger.info("Created default ADMIN role");
        } else {
            logger.info("ADMIN role already exists");
        }
        
        // 检查是否已存在USER角色
        Role existingUserRole = roleRepository.findByName("USER");
        if (existingUserRole == null) {
            Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("普通用户角色");
            roleRepository.save(userRole);
            logger.info("Created default USER role");
        } else {
            logger.info("USER role already exists");
        }
    }
    
    private void createDefaultAdminUser() {
        // 检查是否已存在liaoliao用户
        if (userRepository.findByUsername("liaoliao") == null) {
            User adminUser = new User();
            adminUser.setUsername("liaoliao");
            adminUser.setEmail("liaoliao@example.com");
            adminUser.setEmployeeId("EMP001");
            adminUser.setDepartment("系统管理部");
            
            // 分配ADMIN角色
            Role adminRole = roleRepository.findByName("ADMIN");
            if (adminRole != null) {
                adminUser.setRoles(Collections.singletonList(adminRole));
            }
            
            userRepository.save(adminUser);
            logger.info("Created default admin user: liaoliao");
        } else {
            logger.info("Admin user liaoliao already exists");
        }
    }
}
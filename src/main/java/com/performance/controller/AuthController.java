package com.performance.controller;

import com.performance.model.User;
import com.performance.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * 提供用户认证相关的RESTful API接口
 */
@Api(tags = "用户认证")
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户登录（内部网站鉴权）
     */
    @ApiOperation("用户登录")
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @ApiParam("用户名") @RequestParam String username) {
        try {
            logger.info("User login attempt: {}", username);
            
            // 验证用户凭据（内部网站鉴权）
            String token = userService.authenticateUser(username);
            
            if (token != null) {
                return ResponseEntity.ok().body(Map.of(
                        "success", true,
                        "message", "登录成功",
                        "data", Map.of(
                                "token", token,
                                "username", username
                        )
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "用户不存在"
                ));
            }
            
        } catch (Exception e) {
            logger.error("Failed to login user: {}", username, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "登录失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取当前用户信息
     */
    @ApiOperation("获取当前用户信息")
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String token) {
        try {
            logger.info("Getting current user info");
            
            // 从token中解析用户信息
            User user = userService.getUserFromToken(token);
            
            if (user != null) {
                return ResponseEntity.ok().body(Map.of(
                        "success", true,
                        "data", Map.of(
                                "id", user.getId(),
                                "username", user.getUsername(),
                                "email", user.getEmail(),
                                "employeeId", user.getEmployeeId(),
                                "department", user.getDepartment(),
                                "roles", user.getRoles()
                        )
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "无效的认证信息"
                ));
            }
            
        } catch (Exception e) {
            logger.error("Failed to get current user info", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "获取用户信息失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 内部网站鉴权验证
     */
    @ApiOperation("内部网站鉴权验证")
    @PostMapping("/internal-auth")
    public ResponseEntity<?> internalAuth(
            @ApiParam("员工ID") @RequestParam String employeeId) {
        try {
            logger.info("Internal auth attempt for employee: {}", employeeId);
            
            // 根据员工ID查找用户
            User user = userService.findByEmployeeId(employeeId);
            
            if (user != null) {
                String token = userService.authenticateUser(user.getUsername());
                return ResponseEntity.ok().body(Map.of(
                        "success", true,
                        "message", "鉴权成功",
                        "data", Map.of(
                                "token", token,
                                "username", user.getUsername(),
                                "employeeId", user.getEmployeeId(),
                                "department", user.getDepartment()
                        )
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "员工不存在"
                ));
            }
            
        } catch (Exception e) {
            logger.error("Failed to authenticate employee: {}", employeeId, e);
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "鉴权失败: " + e.getMessage()
            ));
        }
    }
}
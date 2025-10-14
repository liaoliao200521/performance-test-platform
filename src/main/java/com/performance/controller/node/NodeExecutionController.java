package com.performance.controller.node;

import com.performance.engine.node.NodeJMeterExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 节点执行控制器
 * 处理来自中央服务器的执行请求
 */
@RestController
@RequestMapping("/api/node/execution")
public class NodeExecutionController {
    
    private static final Logger logger = LoggerFactory.getLogger(NodeExecutionController.class);
    private static final String UPLOAD_DIR = System.getProperty("java.io.tmpdir") + File.separator + "jmeter_uploads";
    
    @Autowired
    private NodeJMeterExecutor jmeterExecutor;
    
    /**
     * 上传测试脚本
     */
    @PostMapping("/upload-script")
    public ResponseEntity<Map<String, Object>> uploadScript(@RequestParam("file") MultipartFile file) {
        logger.info("Received script upload request");
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查目录是否存在，不存在则创建
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            
            // 保存文件
            file.transferTo(filePath);
            
            // 返回文件路径
            response.put("success", true);
            response.put("message", "Script uploaded successfully");
            response.put("filePath", filePath.toString());
            
            logger.info("Script uploaded successfully: {}", filePath);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            logger.error("Failed to upload script", e);
            response.put("success", false);
            response.put("message", "Failed to upload script: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 启动执行
     */
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startExecution(
            @RequestParam String executionId,
            @RequestParam String scriptPath,
            @RequestBody Map<String, String> parameters) {
        
        logger.info("Received start execution request for: {}", executionId);
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 启动JMeter进程
            jmeterExecutor.startJMeterProcess(executionId, scriptPath, parameters);
            
            response.put("success", true);
            response.put("message", "Execution started successfully");
            response.put("executionId", executionId);
            
            logger.info("Execution started successfully: {}", executionId);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            logger.error("Failed to start execution: {}", executionId, e);
            response.put("success", false);
            response.put("message", "Failed to start execution: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 停止执行
     */
    @PostMapping("/stop")
    public ResponseEntity<Map<String, Object>> stopExecution(@RequestParam String executionId) {
        logger.info("Received stop execution request for: {}", executionId);
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 停止JMeter进程
            jmeterExecutor.stopJMeterProcess(executionId);
            
            response.put("success", true);
            response.put("message", "Execution stopped successfully");
            response.put("executionId", executionId);
            
            logger.info("Execution stopped successfully: {}", executionId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to stop execution: {}", executionId, e);
            response.put("success", false);
            response.put("message", "Failed to stop execution: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取执行状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getExecutionStatus(@RequestParam String executionId) {
        logger.info("Received get status request for execution: {}", executionId);
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean isRunning = jmeterExecutor.isJMeterRunning(executionId);
            
            response.put("success", true);
            response.put("executionId", executionId);
            response.put("isRunning", isRunning);
            response.put("status", isRunning ? "RUNNING" : "STOPPED");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to get execution status: {}", executionId, e);
            response.put("success", false);
            response.put("message", "Failed to get execution status: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 获取节点状态
     */
    @GetMapping("/node-status")
    public ResponseEntity<Map<String, Object>> getNodeStatus() {
        logger.info("Received get node status request");
        Map<String, Object> response = new HashMap<>();
        
        try {
            int runningProcessCount = jmeterExecutor.getRunningProcessCount();
            
            response.put("success", true);
            response.put("status", "HEALTHY");
            response.put("runningProcessCount", runningProcessCount);
            response.put("runningExecutions", jmeterExecutor.getRunningExecutionIds());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Failed to get node status", e);
            response.put("success", false);
            response.put("status", "ERROR");
            response.put("message", "Failed to get node status: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}
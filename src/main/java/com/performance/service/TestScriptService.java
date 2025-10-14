package com.performance.service;

import com.performance.model.TestScript;
import com.performance.model.TestScript.ScriptStatus;
import com.performance.model.TestScript.ScriptType;
import com.performance.model.ScriptVersion;
import com.performance.model.LoadTestEngine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 测试脚本管理Service接口
 */
public interface TestScriptService {
    
    /**
     * 创建脚本
     */
    TestScript createScript(TestScript script);
    
    /**
     * 基于模板创建脚本
     */
    TestScript createScriptFromTemplate(Long templateId, TestScript script);
    
    /**
     * 上传脚本文件
     */
    TestScript uploadScript(MultipartFile file, TestScript script);
    
    /**
     * 更新脚本
     */
    TestScript updateScript(Long id, TestScript script);
    
    /**
     * 删除脚本
     */
    void deleteScript(Long id);
    
    /**
     * 根据ID查找脚本
     */
    Optional<TestScript> findById(Long id);
    
    /**
     * 根据脚本编号查找脚本
     */
    Optional<TestScript> findByScriptCode(String scriptCode);
    
    /**
     * 查找所有脚本
     */
    List<TestScript> findAll();
    
    /**
     * 分页查找脚本
     */
    Page<TestScript> findAll(Pageable pageable);
    
    /**
     * 根据项目ID查找脚本
     */
    List<TestScript> findByProjectId(Long projectId);
    
    /**
     * 根据脚本状态查找脚本
     */
    List<TestScript> findByStatus(ScriptStatus status);
    
    /**
     * 根据脚本类型查找脚本
     */
    List<TestScript> findByType(ScriptType type);
    
    /**
     * 根据创建人查找脚本
     */
    List<TestScript> findByCreator(String creator);
    
    /**
     * 根据分类查找脚本
     */
    List<TestScript> findByCategory(String category);
    
    /**
     * 根据多个条件查询脚本
     */
    Page<TestScript> findByConditions(Long projectId, ScriptStatus status, ScriptType type,
                                     String creator, String maintainer, String category,
                                     LoadTestEngine loadTestEngine, Boolean isTemplate, Pageable pageable);
    
    /**
     * 根据关键词搜索脚本
     */
    Page<TestScript> searchByKeyword(String keyword, Pageable pageable);
    
    /**
     * 根据时间范围查找脚本
     */
    List<TestScript> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找模板脚本
     */
    List<TestScript> findTemplateScripts();
    
    /**
     * 查找最近修改的脚本
     */
    List<TestScript> findRecentlyModified(int hours);
    
    /**
     * 查找最常用的脚本
     */
    Page<TestScript> findMostUsedScripts(Pageable pageable);
    
    /**
     * 验证脚本
     */
    TestScript validateScript(Long id);
    
    /**
     * 发布脚本
     */
    TestScript publishScript(Long id);
    
    /**
     * 废弃脚本
     */
    TestScript deprecateScript(Long id, String reason);
    
    /**
     * 归档脚本
     */
    TestScript archiveScript(Long id);
    
    /**
     * 复制脚本
     */
    TestScript copyScript(Long id, String newName);
    
    /**
     * 创建脚本版本
     */
    ScriptVersion createVersion(Long scriptId, String version, String changeLog);
    
    /**
     * 切换到指定版本
     */
    TestScript switchToVersion(Long scriptId, String version);
    
    /**
     * 获取脚本版本历史
     */
    List<ScriptVersion> getVersionHistory(Long scriptId);
    
    /**
     * 下载脚本文件
     */
    byte[] downloadScript(Long id);
    
    /**
     * 获取脚本内容
     */
    String getScriptContent(Long id);
    
    /**
     * 更新脚本内容
     */
    TestScript updateScriptContent(Long id, String content);
    
    /**
     * 更新脚本参数配置
     */
    TestScript updateParameters(Long id, Map<String, Object> parameters);
    
    /**
     * 更新脚本变量配置
     */
    TestScript updateVariables(Long id, Map<String, Object> variables);
    
    /**
     * 记录脚本执行
     */
    TestScript recordExecution(Long id, String result);
    
    /**
     * 生成脚本编号
     */
    String generateScriptCode(Long projectId, ScriptType type);
    
    /**
     * 验证脚本编号是否唯一
     */
    boolean isScriptCodeUnique(String scriptCode);
    
    /**
     * 获取脚本统计信息
     */
    Map<String, Object> getScriptStatistics();
    
    /**
     * 获取各状态脚本数量统计
     */
    Map<ScriptStatus, Long> getStatusStatistics();
    
    /**
     * 获取各类型脚本数量统计
     */
    Map<ScriptType, Long> getTypeStatistics();
    
    /**
     * 获取各分类脚本数量统计
     */
    Map<String, Long> getCategoryStatistics();
    
    /**
     * 批量更新脚本状态
     */
    List<TestScript> batchUpdateStatus(List<Long> ids, ScriptStatus status);
    
    /**
     * 批量删除脚本
     */
    void batchDeleteScripts(List<Long> ids);
    
    /**
     * 导出脚本
     */
    byte[] exportScript(Long id);
    
    /**
     * 批量导出脚本
     */
    byte[] batchExportScripts(List<Long> ids);
    
    /**
     * 导入脚本
     */
    TestScript importScript(MultipartFile file, Long projectId);
    
    /**
     * 检查脚本完整性
     */
    boolean checkScriptIntegrity(Long id);
    
    /**
     * 清理过期脚本
     */
    void cleanupExpiredScripts(int days);
}
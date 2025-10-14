package com.performance.service.impl;

import com.performance.model.TestScript;
import com.performance.model.TestScript.ScriptStatus;
import com.performance.model.TestScript.ScriptType;
import com.performance.model.ScriptVersion;
import com.performance.model.ScriptTemplate;
import com.performance.model.LoadTestEngine;
import com.performance.repository.TestScriptRepository;
import com.performance.repository.ScriptVersionRepository;
import com.performance.repository.ScriptTemplateRepository;
import com.performance.service.TestScriptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 测试脚本管理Service实现类
 */
@Service
@Transactional
public class TestScriptServiceImpl implements TestScriptService {
    
    private static final Logger logger = LoggerFactory.getLogger(TestScriptServiceImpl.class);
    
    @Autowired
    private TestScriptRepository scriptRepository;
    
    @Autowired
    private ScriptVersionRepository versionRepository;
    
    @Autowired
    private ScriptTemplateRepository templateRepository;
    
    @Override
    public TestScript createScript(TestScript script) {
        logger.info("Creating test script: {}", script.getName());
        
        // 验证必填字段
        validateScript(script);
        
        // 生成脚本编号（如果未提供）
        if (script.getScriptCode() == null || script.getScriptCode().isEmpty()) {
            script.setScriptCode(generateScriptCode(
                script.getProject() != null ? script.getProject().getId() : null, 
                script.getType()));
        }
        
        // 验证脚本编号唯一性
        if (!isScriptCodeUnique(script.getScriptCode())) {
            throw new IllegalArgumentException("脚本编号已存在: " + script.getScriptCode());
        }
        
        // 计算内容哈希值
        if (script.getContent() != null) {
            script.setFileHash(calculateHash(script.getContent()));
        }
        
        // 保存脚本
        TestScript savedScript = scriptRepository.save(script);
        
        // 创建初始版本
        createInitialVersion(savedScript);
        
        logger.info("Created test script with ID: {}", savedScript.getId());
        return savedScript;
    }
    
    @Override
    public TestScript createScriptFromTemplate(Long templateId, TestScript script) {
        logger.info("Creating script from template ID: {}", templateId);
        
        Optional<ScriptTemplate> templateOpt = templateRepository.findById(templateId);
        if (!templateOpt.isPresent()) {
            throw new IllegalArgumentException("模板不存在，ID: " + templateId);
        }
        
        ScriptTemplate template = templateOpt.get();
        
        // 基于模板设置脚本属性
        script.setType(template.getType());
        script.setLoadTestEngine(LoadTestEngine.JMETER); // 默认使用JMeter
        script.setContent(template.getContent());
        script.setParameters(template.getDefaultParameters());
        script.setVariables(template.getDefaultVariables());
        script.setTemplateScript(template);
        
        // 更新模板使用次数
        template.setUsageCount(template.getUsageCount() + 1);
        templateRepository.save(template);
        
        return createScript(script);
    }
    
    @Override
    public TestScript uploadScript(MultipartFile file, TestScript script) {
        logger.info("Uploading script file: {}", file.getOriginalFilename());
        
        try {
            // 读取文件内容
            String content = new String(file.getBytes(), "UTF-8");
            script.setContent(content);
            script.setFileSize(file.getSize());
            script.setFileHash(calculateHash(content));
            
            // 根据文件扩展名推断脚本类型
            String filename = file.getOriginalFilename();
            if (filename != null) {
                if (filename.endsWith(".jmx")) {
                    script.setType(ScriptType.JMETER);
                    script.setLoadTestEngine(LoadTestEngine.JMETER);
                } else if (filename.endsWith(".scala")) {
                    script.setType(ScriptType.GATLING);
                    script.setLoadTestEngine(LoadTestEngine.GATLING);
                }
            }
            
            return createScript(script);
            
        } catch (Exception e) {
            throw new RuntimeException("文件上传失败", e);
        }
    }
    
    @Override
    public TestScript updateScript(Long id, TestScript script) {
        logger.info("Updating script with ID: {}", id);
        
        TestScript existing = getScriptById(id);
        
        // 更新可修改字段
        updateScriptFields(existing, script);
        
        // 如果内容发生变化，重新计算哈希值
        if (script.getContent() != null && !script.getContent().equals(existing.getContent())) {
            existing.setContent(script.getContent());
            existing.setFileHash(calculateHash(script.getContent()));
            existing.setStatus(ScriptStatus.DRAFT); // 内容变更后需要重新验证
        }
        
        return scriptRepository.save(existing);
    }
    
    @Override
    public void deleteScript(Long id) {
        logger.info("Deleting script with ID: {}", id);
        
        if (!scriptRepository.existsById(id)) {
            throw new IllegalArgumentException("脚本不存在，ID: " + id);
        }
        
        scriptRepository.deleteById(id);
        logger.info("Deleted script with ID: {}", id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TestScript> findById(Long id) {
        return scriptRepository.findById(id);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<TestScript> findByScriptCode(String scriptCode) {
        return scriptRepository.findByScriptCode(scriptCode);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findAll() {
        return scriptRepository.findAll();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestScript> findAll(Pageable pageable) {
        return scriptRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findByProjectId(Long projectId) {
        return scriptRepository.findByProjectIdOrderByCreatedAtDesc(projectId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findByStatus(ScriptStatus status) {
        return scriptRepository.findByStatusOrderByCreatedAtDesc(status);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findByType(ScriptType type) {
        return scriptRepository.findByTypeOrderByCreatedAtDesc(type);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findByCreator(String creator) {
        return scriptRepository.findByCreatorOrderByCreatedAtDesc(creator);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findByCategory(String category) {
        return scriptRepository.findByCategoryOrderByCreatedAtDesc(category);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestScript> findByConditions(Long projectId, ScriptStatus status, ScriptType type,
                                            String creator, String maintainer, String category,
                                            LoadTestEngine loadTestEngine, Boolean isTemplate, Pageable pageable) {
        return scriptRepository.findByConditions(projectId, status, type, creator, maintainer, 
                                                category, loadTestEngine, isTemplate, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestScript> searchByKeyword(String keyword, Pageable pageable) {
        return scriptRepository.searchByKeyword(keyword, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return scriptRepository.findByTimeRange(startTime, endTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findTemplateScripts() {
        return scriptRepository.findByIsTemplateOrderByCreatedAtDesc(true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<TestScript> findRecentlyModified(int hours) {
        LocalDateTime sinceTime = LocalDateTime.now().minusHours(hours);
        return scriptRepository.findRecentlyModified(sinceTime);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<TestScript> findMostUsedScripts(Pageable pageable) {
        return scriptRepository.findMostUsedScripts(pageable);
    }
    
    @Override
    public TestScript validateScript(Long id) {
        logger.info("Validating script with ID: {}", id);
        
        TestScript script = getScriptById(id);
        
        try {
            // TODO: 实现具体的脚本验证逻辑
            // 这里可以根据脚本类型调用不同的验证器
            boolean isValid = performScriptValidation(script);
            
            if (isValid) {
                script.setStatus(ScriptStatus.VALID);
                script.setValidationStatus("PASSED");
                script.setValidationMessage("脚本验证通过");
            } else {
                script.setStatus(ScriptStatus.INVALID);
                script.setValidationStatus("FAILED");
                script.setValidationMessage("脚本验证失败");
            }
            
        } catch (Exception e) {
            script.setStatus(ScriptStatus.INVALID);
            script.setValidationStatus("ERROR");
            script.setValidationMessage("验证过程出现错误: " + e.getMessage());
            logger.error("Script validation error", e);
        }
        
        return scriptRepository.save(script);
    }
    
    @Override
    public TestScript publishScript(Long id) {
        logger.info("Publishing script with ID: {}", id);
        
        TestScript script = getScriptById(id);
        
        if (script.getStatus() != ScriptStatus.VALID) {
            throw new IllegalStateException("只有验证通过的脚本可以发布");
        }
        
        script.setStatus(ScriptStatus.PUBLISHED);
        return scriptRepository.save(script);
    }
    
    @Override
    public TestScript deprecateScript(Long id, String reason) {
        logger.info("Deprecating script with ID: {}", id);
        
        TestScript script = getScriptById(id);
        script.setStatus(ScriptStatus.DEPRECATED);
        script.setValidationMessage(reason);
        
        return scriptRepository.save(script);
    }
    
    @Override
    public TestScript copyScript(Long id, String newName) {
        logger.info("Copying script with ID: {} to new name: {}", id, newName);
        
        TestScript original = getScriptById(id);
        
        TestScript copy = new TestScript();
        copy.setName(newName);
        copy.setDescription("复制自: " + original.getName());
        copy.setProject(original.getProject());
        copy.setType(original.getType());
        copy.setCreator(original.getCreator());
        copy.setCategory(original.getCategory());
        copy.setLoadTestEngine(original.getLoadTestEngine());
        copy.setContent(original.getContent());
        copy.setParameters(original.getParameters());
        copy.setVariables(original.getVariables());
        copy.setTestData(original.getTestData());
        copy.setParentScript(original);
        
        return createScript(copy);
    }
    
    @Override
    public String generateScriptCode(Long projectId, ScriptType type) {
        String projectPrefix = projectId != null ? projectId.toString() : "0";
        String typePrefix = type.name().substring(0, Math.min(3, type.name().length())).toUpperCase();
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        
        return "SCR-" + projectPrefix + "-" + typePrefix + "-" + timestamp;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isScriptCodeUnique(String scriptCode) {
        return !scriptRepository.existsByScriptCode(scriptCode);
    }
    
    // 其他方法实现...
    @Override
    public ScriptVersion createVersion(Long scriptId, String version, String changeLog) {
        TestScript script = getScriptById(scriptId);
        
        ScriptVersion scriptVersion = new ScriptVersion();
        scriptVersion.setScript(script);
        scriptVersion.setVersion(version);
        scriptVersion.setChangeLog(changeLog);
        scriptVersion.setCreator(script.getCreator());
        scriptVersion.setContent(script.getContent());
        scriptVersion.setFilePath(script.getFilePath());
        scriptVersion.setFileSize(script.getFileSize());
        scriptVersion.setFileHash(script.getFileHash());
        scriptVersion.setParameters(script.getParameters());
        scriptVersion.setVariables(script.getVariables());
        
        return versionRepository.save(scriptVersion);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getScriptStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalCount = scriptRepository.count();
        stats.put("totalCount", totalCount);
        
        stats.put("statusStatistics", getStatusStatistics());
        stats.put("typeStatistics", getTypeStatistics());
        stats.put("categoryStatistics", getCategoryStatistics());
        
        return stats;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<ScriptStatus, Long> getStatusStatistics() {
        List<Object[]> results = scriptRepository.countByStatus();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (ScriptStatus) row[0],
                        row -> (Long) row[1],
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<ScriptType, Long> getTypeStatistics() {
        List<Object[]> results = scriptRepository.countByType();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (ScriptType) row[0],
                        row -> (Long) row[1],
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Long> getCategoryStatistics() {
        List<Object[]> results = scriptRepository.countByCategory();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> (Long) row[1],
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));
    }
    
    // 私有辅助方法
    
    private TestScript getScriptById(Long id) {
        return scriptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("脚本不存在，ID: " + id));
    }
    
    private void validateScript(TestScript script) {
        if (script.getName() == null || script.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("脚本名称不能为空");
        }
        
        if (script.getCreator() == null || script.getCreator().trim().isEmpty()) {
            throw new IllegalArgumentException("脚本创建人不能为空");
        }
        
        if (script.getType() == null) {
            throw new IllegalArgumentException("脚本类型不能为空");
        }
    }
    
    private void updateScriptFields(TestScript existing, TestScript updated) {
        if (updated.getName() != null) {
            existing.setName(updated.getName());
        }
        if (updated.getDescription() != null) {
            existing.setDescription(updated.getDescription());
        }
        if (updated.getMaintainer() != null) {
            existing.setMaintainer(updated.getMaintainer());
        }
        if (updated.getCategory() != null) {
            existing.setCategory(updated.getCategory());
        }
        if (updated.getTags() != null) {
            existing.setTags(updated.getTags());
        }
        if (updated.getParameters() != null) {
            existing.setParameters(updated.getParameters());
        }
        if (updated.getVariables() != null) {
            existing.setVariables(updated.getVariables());
        }
        if (updated.getTestData() != null) {
            existing.setTestData(updated.getTestData());
        }
    }
    
    private String calculateHash(String content) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(content.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            logger.warn("Failed to calculate hash", e);
            return null;
        }
    }
    
    private void createInitialVersion(TestScript script) {
        ScriptVersion version = new ScriptVersion();
        version.setScript(script);
        version.setVersion("1.0.0");
        version.setChangeLog("初始版本");
        version.setCreator(script.getCreator());
        version.setContent(script.getContent());
        version.setFilePath(script.getFilePath());
        version.setFileSize(script.getFileSize());
        version.setFileHash(script.getFileHash());
        version.setParameters(script.getParameters());
        version.setVariables(script.getVariables());
        version.setIsCurrent(true);
        
        versionRepository.save(version);
    }
    
    private boolean performScriptValidation(TestScript script) {
        // TODO: 实现具体的脚本验证逻辑
        // 可以根据脚本类型调用不同的验证器
        return script.getContent() != null && !script.getContent().trim().isEmpty();
    }
    
    // 暂时简化实现的方法
    @Override
    public TestScript archiveScript(Long id) {
        TestScript script = getScriptById(id);
        script.setStatus(ScriptStatus.ARCHIVED);
        return scriptRepository.save(script);
    }
    
    @Override
    public TestScript switchToVersion(Long scriptId, String version) {
        // TODO: 实现版本切换逻辑
        throw new UnsupportedOperationException("版本切换功能待实现");
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ScriptVersion> getVersionHistory(Long scriptId) {
        return versionRepository.findByScriptIdOrderByCreatedAtDesc(scriptId);
    }
    
    @Override
    public byte[] downloadScript(Long id) {
        // TODO: 实现脚本下载功能
        throw new UnsupportedOperationException("脚本下载功能待实现");
    }
    
    @Override
    @Transactional(readOnly = true)
    public String getScriptContent(Long id) {
        TestScript script = getScriptById(id);
        return script.getContent();
    }
    
    @Override
    public TestScript updateScriptContent(Long id, String content) {
        TestScript script = getScriptById(id);
        script.setContent(content);
        script.setFileHash(calculateHash(content));
        return scriptRepository.save(script);
    }
    
    @Override
    public TestScript updateParameters(Long id, Map<String, Object> parameters) {
        TestScript script = getScriptById(id);
        // TODO: 将Map转换为JSON字符串
        script.setParameters(parameters.toString());
        return scriptRepository.save(script);
    }
    
    @Override
    public TestScript updateVariables(Long id, Map<String, Object> variables) {
        TestScript script = getScriptById(id);
        // TODO: 将Map转换为JSON字符串
        script.setVariables(variables.toString());
        return scriptRepository.save(script);
    }
    
    @Override
    public TestScript recordExecution(Long id, String result) {
        TestScript script = getScriptById(id);
        script.setExecutionCount(script.getExecutionCount() + 1);
        script.setLastExecutionTime(LocalDateTime.now());
        script.setLastExecutionResult(result);
        return scriptRepository.save(script);
    }
    
    @Override
    public List<TestScript> batchUpdateStatus(List<Long> ids, ScriptStatus status) {
        List<TestScript> scripts = new ArrayList<>();
        for (Long id : ids) {
            Optional<TestScript> scriptOpt = scriptRepository.findById(id);
            if (scriptOpt.isPresent()) {
                TestScript script = scriptOpt.get();
                script.setStatus(status);
                scripts.add(scriptRepository.save(script));
            }
        }
        return scripts;
    }
    
    @Override
    public void batchDeleteScripts(List<Long> ids) {
        scriptRepository.deleteAllById(ids);
    }
    
    @Override
    public byte[] exportScript(Long id) {
        // TODO: 实现脚本导出功能
        throw new UnsupportedOperationException("脚本导出功能待实现");
    }
    
    @Override
    public byte[] batchExportScripts(List<Long> ids) {
        // TODO: 实现批量脚本导出功能
        throw new UnsupportedOperationException("批量脚本导出功能待实现");
    }
    
    @Override
    public TestScript importScript(MultipartFile file, Long projectId) {
        // TODO: 实现脚本导入功能
        throw new UnsupportedOperationException("脚本导入功能待实现");
    }
    
    @Override
    public boolean checkScriptIntegrity(Long id) {
        // TODO: 实现脚本完整性检查
        return true;
    }
    
    @Override
    public void cleanupExpiredScripts(int days) {
        // TODO: 实现过期脚本清理
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(days);
        List<TestScript> expiredScripts = scriptRepository.findUnusedScripts(cutoffTime);
        logger.info("Found {} expired scripts for cleanup", expiredScripts.size());
    }
}
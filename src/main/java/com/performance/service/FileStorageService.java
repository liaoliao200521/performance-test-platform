package com.performance.service;

import com.performance.model.StorageFile;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.util.List;

/**
 * 文件存储服务接口
 */
public interface FileStorageService {
    
    /**
     * 上传文件到OSS
     */
    StorageFile uploadFile(MultipartFile file, String fileType, String description, 
                          String tags, String version, String uploader);
    
    /**
     * 上传JMX测试脚本文件
     */
    StorageFile uploadJmxFile(MultipartFile file, String description, String tags, 
                             String version, String uploader);
    
    /**
     * 上传CSV数据文件
     */
    StorageFile uploadCsvFile(MultipartFile file, String description, String tags, 
                             String version, String uploader);
    
    /**
     * 上传插件文件
     */
    StorageFile uploadPluginFile(MultipartFile file, String description, String tags, 
                                String version, String uploader);
    
    /**
     * 下载文件
     */
    InputStream downloadFile(Long fileId);
    
    /**
     * 获取文件信息
     */
    StorageFile getFileInfo(Long fileId);
    
    /**
     * 获取文件访问URL
     */
    String getFileUrl(Long fileId);
    
    /**
     * 删除文件
     */
    void deleteFile(Long fileId);
    
    /**
     * 更新文件信息
     */
    StorageFile updateFileInfo(StorageFile storageFile);
    
    /**
     * 获取所有文件
     */
    List<StorageFile> getAllFiles();
    
    /**
     * 根据文件类型获取文件列表
     */
    List<StorageFile> getFilesByType(String fileType);
    
    /**
     * 根据项目ID获取文件列表
     */
    List<StorageFile> getFilesByProjectId(Long projectId);
    
    /**
     * 根据测试用例ID获取文件列表
     */
    List<StorageFile> getFilesByTestCaseId(Long testCaseId);
    
    /**
     * 根据测试用例集ID获取文件列表
     */
    List<StorageFile> getFilesByTestSuiteId(Long testSuiteId);
    
    /**
     * 搜索文件
     */
    List<StorageFile> searchFiles(String keyword);
    
    /**
     * 根据标签搜索文件
     */
    List<StorageFile> searchFilesByTags(String tags);
    
    /**
     * 获取文件统计信息
     */
    FileStatistics getFileStatistics();
    
    /**
     * 设置文件过期时间
     */
    StorageFile setFileExpireTime(Long fileId, Long expireDays);
    
    /**
     * 设置文件公开访问
     */
    StorageFile setFilePublicAccess(Long fileId, boolean isPublic);
    
    /**
     * 生成文件预签名URL
     */
    String generatePresignedUrl(Long fileId, Long expireSeconds);
    
    /**
     * 文件统计信息
     */
    class FileStatistics {
        private Long totalFiles;
        private Long totalSize;
        private Long jmxFiles;
        private Long csvFiles;
        private Long pluginFiles;
        private Long otherFiles;
        
        // Getters and Setters
        public Long getTotalFiles() { return totalFiles; }
        public void setTotalFiles(Long totalFiles) { this.totalFiles = totalFiles; }
        
        public Long getTotalSize() { return totalSize; }
        public void setTotalSize(Long totalSize) { this.totalSize = totalSize; }
        
        public Long getJmxFiles() { return jmxFiles; }
        public void setJmxFiles(Long jmxFiles) { this.jmxFiles = jmxFiles; }
        
        public Long getCsvFiles() { return csvFiles; }
        public void setCsvFiles(Long csvFiles) { this.csvFiles = csvFiles; }
        
        public Long getPluginFiles() { return pluginFiles; }
        public void setPluginFiles(Long pluginFiles) { this.pluginFiles = pluginFiles; }
        
        public Long getOtherFiles() { return otherFiles; }
        public void setOtherFiles(Long otherFiles) { this.otherFiles = otherFiles; }
    }
}






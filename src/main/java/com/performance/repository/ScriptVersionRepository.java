package com.performance.repository;

import com.performance.model.ScriptVersion;
import com.performance.model.ScriptVersion.VersionStatus;
import com.performance.model.TestScript;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 脚本版本管理Repository接口
 */
@Repository
public interface ScriptVersionRepository extends JpaRepository<ScriptVersion, Long> {
    
    /**
     * 根据脚本ID查找版本列表
     */
    List<ScriptVersion> findByScriptIdOrderByCreatedAtDesc(Long scriptId);
    
    /**
     * 根据脚本和版本号查找特定版本
     */
    Optional<ScriptVersion> findByScriptAndVersion(TestScript script, String version);
    
    /**
     * 根据脚本查找当前版本
     */
    Optional<ScriptVersion> findByScriptAndIsCurrentTrue(TestScript script);
    
    /**
     * 根据脚本查找稳定版本列表
     */
    List<ScriptVersion> findByScriptAndIsStableTrueOrderByCreatedAtDesc(TestScript script);
    
    /**
     * 根据创建人查找版本列表
     */
    List<ScriptVersion> findByCreatorOrderByCreatedAtDesc(String creator);
    
    /**
     * 根据版本状态查找版本列表
     */
    List<ScriptVersion> findByStatusOrderByCreatedAtDesc(VersionStatus status);
    
    /**
     * 根据时间范围查找版本
     */
    @Query("SELECT v FROM ScriptVersion v WHERE v.createdAt BETWEEN :startTime AND :endTime ORDER BY v.createdAt DESC")
    List<ScriptVersion> findByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找最新的版本
     */
    Optional<ScriptVersion> findFirstByScriptOrderByCreatedAtDesc(TestScript script);
    
    /**
     * 统计各状态的版本数量
     */
    @Query("SELECT v.status, COUNT(v) FROM ScriptVersion v GROUP BY v.status")
    List<Object[]> countByStatus();
    
    /**
     * 统计创建人的版本数量
     */
    @Query("SELECT v.creator, COUNT(v) FROM ScriptVersion v GROUP BY v.creator")
    List<Object[]> countByCreator();
    
    /**
     * 统计脚本的版本数量
     */
    @Query("SELECT v.script.id, v.script.name, COUNT(v) FROM ScriptVersion v GROUP BY v.script.id, v.script.name")
    List<Object[]> countByScript();
    
    /**
     * 查找下载次数最多的版本
     */
    @Query("SELECT v FROM ScriptVersion v ORDER BY v.downloadCount DESC")
    Page<ScriptVersion> findMostDownloadedVersions(Pageable pageable);
    
    /**
     * 根据脚本ID查找版本数量
     */
    long countByScriptId(Long scriptId);
    
    /**
     * 根据文件哈希查找版本
     */
    List<ScriptVersion> findByFileHash(String fileHash);
    
    /**
     * 删除指定时间之前的旧版本
     */
    @Query("SELECT v FROM ScriptVersion v WHERE v.createdAt < :cutoffTime AND v.isCurrent = false AND v.isStable = false")
    List<ScriptVersion> findOldVersionsForCleanup(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 查找孤立的版本（脚本已删除但版本仍存在）
     */
    @Query("SELECT v FROM ScriptVersion v WHERE v.script IS NULL")
    List<ScriptVersion> findOrphanedVersions();
    
    /**
     * 检查版本号在脚本中是否唯一
     */
    boolean existsByScriptAndVersion(TestScript script, String version);
    
    /**
     * 获取脚本的版本总数
     */
    @Query("SELECT COUNT(v) FROM ScriptVersion v WHERE v.script = :script")
    long getTotalVersionCount(@Param("script") TestScript script);
    
    /**
     * 获取脚本的稳定版本数量
     */
    @Query("SELECT COUNT(v) FROM ScriptVersion v WHERE v.script = :script AND v.isStable = true")
    long getStableVersionCount(@Param("script") TestScript script);
}
package com.performance.repository;

import com.performance.model.ScenarioVariable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 场景变量Repository接口
 * 提供场景变量的数据访问功能
 */
@Repository
public interface ScenarioVariableRepository extends JpaRepository<ScenarioVariable, Long> {
    
    /**
     * 根据场景配置ID查找所有变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId")
    List<ScenarioVariable> findByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 根据场景配置ID分页查询变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId")
    Page<ScenarioVariable> findByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId, Pageable pageable);
    
    /**
     * 根据场景配置ID和变量名称查找变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId AND v.name = :name")
    Optional<ScenarioVariable> findByScenarioConfigIdAndName(@Param("scenarioConfigId") Long scenarioConfigId, @Param("name") String name);
    
    /**
     * 根据变量名称查找变量
     */
    List<ScenarioVariable> findByNameContainingIgnoreCase(String name);
    
    /**
     * 根据变量类型查找变量
     */
    List<ScenarioVariable> findByType(ScenarioVariable.VariableType type);
    
    /**
     * 根据数据类型查找变量
     */
    List<ScenarioVariable> findByDataType(ScenarioVariable.DataType dataType);
    
    /**
     * 根据变量作用域查找变量
     */
    List<ScenarioVariable> findByScope(ScenarioVariable.VariableScope scope);
    
    /**
     * 根据数据源类型查找变量
     */
    List<ScenarioVariable> findByDataSourceType(ScenarioVariable.DataSourceType dataSourceType);
    
    /**
     * 根据更新策略查找变量
     */
    List<ScenarioVariable> findByUpdateStrategy(ScenarioVariable.UpdateStrategy updateStrategy);
    
    /**
     * 查找必需的变量
     */
    List<ScenarioVariable> findByIsRequiredTrue();
    
    /**
     * 查找加密的变量
     */
    List<ScenarioVariable> findByIsEncryptedTrue();
    
    /**
     * 根据场景配置ID查找必需的变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId AND v.isRequired = true")
    List<ScenarioVariable> findByScenarioConfigIdAndIsRequiredTrue(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 根据场景配置ID查找加密的变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId AND v.isEncrypted = true")
    List<ScenarioVariable> findByScenarioConfigIdAndIsEncryptedTrue(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 根据场景配置ID和变量类型查找变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId AND v.type = :type")
    List<ScenarioVariable> findByScenarioConfigIdAndType(@Param("scenarioConfigId") Long scenarioConfigId, @Param("type") ScenarioVariable.VariableType type);
    
    /**
     * 根据场景配置ID和作用域查找变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId AND v.scope = :scope")
    List<ScenarioVariable> findByScenarioConfigIdAndScope(@Param("scenarioConfigId") Long scenarioConfigId, @Param("scope") ScenarioVariable.VariableScope scope);
    
    /**
     * 根据场景配置ID和数据源类型查找变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId AND v.dataSourceType = :dataSourceType")
    List<ScenarioVariable> findByScenarioConfigIdAndDataSourceType(
            @Param("scenarioConfigId") Long scenarioConfigId, @Param("dataSourceType") ScenarioVariable.DataSourceType dataSourceType);
    
    /**
     * 根据数据文件路径查找变量
     */
    List<ScenarioVariable> findByDataFilePath(String dataFilePath);
    
    /**
     * 根据CSV列名查找变量
     */
    List<ScenarioVariable> findByCsvColumnName(String csvColumnName);
    
    /**
     * 根据多个条件查询变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE " +
           "v.scenarioConfig.id = :scenarioConfigId AND " +
           "(:type IS NULL OR v.type = :type) AND " +
           "(:dataType IS NULL OR v.dataType = :dataType) AND " +
           "(:scope IS NULL OR v.scope = :scope) AND " +
           "(:isRequired IS NULL OR v.isRequired = :isRequired)")
    List<ScenarioVariable> findByMultipleConditions(
            @Param("scenarioConfigId") Long scenarioConfigId,
            @Param("type") ScenarioVariable.VariableType type,
            @Param("dataType") ScenarioVariable.DataType dataType,
            @Param("scope") ScenarioVariable.VariableScope scope,
            @Param("isRequired") Boolean isRequired);
    
    /**
     * 根据标签查找变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.tags LIKE %:tag%")
    List<ScenarioVariable> findByTag(@Param("tag") String tag);
    
    /**
     * 查找有默认值的变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.defaultValue IS NOT NULL AND v.defaultValue != ''")
    List<ScenarioVariable> findVariablesWithDefaultValue();
    
    /**
     * 查找有当前值的变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.currentValue IS NOT NULL AND v.currentValue != ''")
    List<ScenarioVariable> findVariablesWithCurrentValue();
    
    /**
     * 查找有验证规则的变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.validationRules IS NOT NULL AND v.validationRules != ''")
    List<ScenarioVariable> findVariablesWithValidationRules();
    
    /**
     * 查找有生成规则的变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.generationRule IS NOT NULL AND v.generationRule != ''")
    List<ScenarioVariable> findVariablesWithGenerationRule();
    
    /**
     * 查找有依赖关系的变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.dependentVariables IS NOT NULL AND v.dependentVariables != ''")
    List<ScenarioVariable> findVariablesWithDependencies();
    
    /**
     * 查找有SQL查询的变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.sqlQuery IS NOT NULL AND v.sqlQuery != ''")
    List<ScenarioVariable> findVariablesWithSqlQuery();
    
    /**
     * 根据最小值范围查找变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.minValue = :minValue")
    List<ScenarioVariable> findByMinValue(@Param("minValue") String minValue);
    
    /**
     * 根据最大值范围查找变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.maxValue = :maxValue")
    List<ScenarioVariable> findByMaxValue(@Param("maxValue") String maxValue);
    
    /**
     * 根据模式查找变量
     */
    @Query("SELECT v FROM ScenarioVariable v WHERE v.pattern = :pattern")
    List<ScenarioVariable> findByPattern(@Param("pattern") String pattern);
    
    /**
     * 根据前缀查找变量
     */
    List<ScenarioVariable> findByPrefix(String prefix);
    
    /**
     * 根据后缀查找变量
     */
    List<ScenarioVariable> findBySuffix(String suffix);
    
    /**
     * 根据字符串长度查找变量
     */
    List<ScenarioVariable> findByStringLength(Integer stringLength);
    
    /**
     * 根据更新频率查找变量
     */
    List<ScenarioVariable> findByUpdateFrequency(Integer updateFrequency);
    
    /**
     * 统计指定场景配置的变量数量
     */
    @Query("SELECT COUNT(v) FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId")
    long countByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 统计指定类型的变量数量
     */
    long countByType(ScenarioVariable.VariableType type);
    
    /**
     * 统计指定数据类型的变量数量
     */
    long countByDataType(ScenarioVariable.DataType dataType);
    
    /**
     * 统计指定作用域的变量数量
     */
    long countByScope(ScenarioVariable.VariableScope scope);
    
    /**
     * 统计指定数据源类型的变量数量
     */
    long countByDataSourceType(ScenarioVariable.DataSourceType dataSourceType);
    
    /**
     * 统计必需变量数量
     */
    long countByIsRequiredTrue();
    
    /**
     * 统计加密变量数量
     */
    long countByIsEncryptedTrue();
    
    /**
     * 统计指定场景配置的必需变量数量
     */
    @Query("SELECT COUNT(v) FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId AND v.isRequired = true")
    long countByScenarioConfigIdAndIsRequiredTrue(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 检查变量名称是否存在
     */
    @Query("SELECT COUNT(v) > 0 FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId AND v.name = :name")
    boolean existsByScenarioConfigIdAndName(@Param("scenarioConfigId") Long scenarioConfigId, @Param("name") String name);
    
    /**
     * 删除指定场景配置的所有变量
     */
    @Query("DELETE FROM ScenarioVariable v WHERE v.scenarioConfig.id = :scenarioConfigId")
    void deleteByScenarioConfigId(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 删除指定数据文件路径的所有变量
     */
    void deleteByDataFilePath(String dataFilePath);
    
    /**
     * 查找变量类型统计信息
     */
    @Query("SELECT v.type, COUNT(v) FROM ScenarioVariable v " +
           "WHERE (:scenarioConfigId IS NULL OR v.scenarioConfig.id = :scenarioConfigId) " +
           "GROUP BY v.type")
    List<Object[]> getVariableTypeStatistics(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 查找数据类型统计信息
     */
    @Query("SELECT v.dataType, COUNT(v) FROM ScenarioVariable v " +
           "WHERE (:scenarioConfigId IS NULL OR v.scenarioConfig.id = :scenarioConfigId) " +
           "GROUP BY v.dataType")
    List<Object[]> getDataTypeStatistics(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 查找作用域统计信息
     */
    @Query("SELECT v.scope, COUNT(v) FROM ScenarioVariable v " +
           "WHERE (:scenarioConfigId IS NULL OR v.scenarioConfig.id = :scenarioConfigId) " +
           "GROUP BY v.scope")
    List<Object[]> getScopeStatistics(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 查找数据源类型统计信息
     */
    @Query("SELECT v.dataSourceType, COUNT(v) FROM ScenarioVariable v " +
           "WHERE v.dataSourceType IS NOT NULL AND " +
           "(:scenarioConfigId IS NULL OR v.scenarioConfig.id = :scenarioConfigId) " +
           "GROUP BY v.dataSourceType")
    List<Object[]> getDataSourceTypeStatistics(@Param("scenarioConfigId") Long scenarioConfigId);
    
    /**
     * 批量更新变量的当前值
     */
    @Query("UPDATE ScenarioVariable v SET v.currentValue = :currentValue " +
           "WHERE v.scenarioConfig.id = :scenarioConfigId AND v.name = :name")
    int updateCurrentValue(
            @Param("scenarioConfigId") Long scenarioConfigId,
            @Param("name") String name,
            @Param("currentValue") String currentValue);
    
    /**
     * 批量清空变量的当前值
     */
    @Query("UPDATE ScenarioVariable v SET v.currentValue = NULL " +
           "WHERE v.scenarioConfig.id = :scenarioConfigId")
    int clearCurrentValues(@Param("scenarioConfigId") Long scenarioConfigId);
}
package com.performance.model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 场景变量模型类
 * 用于定义场景配置中的变量管理
 */
@Entity
@Table(name = "scenario_variables")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ScenarioVariable {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scenario_config_id", nullable = true)
    private ScenarioConfig scenarioConfig;
    
    // 添加scenarioConfigId字段，用于存储场景配置ID
    @Column(name = "scenario_config_id", insertable = false, updatable = false)
    private Long scenarioConfigId;
    
    @NotBlank(message = "变量名称不能为空")
    @Column(nullable = false, length = 100)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @NotNull(message = "变量类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VariableType type;
    
    @NotNull(message = "数据类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "data_type", nullable = false, length = 20)
    private DataType dataType = DataType.STRING;
    
    @NotNull(message = "变量作用域不能为空")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private VariableScope scope = VariableScope.GLOBAL;
    
    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;
    
    @Column(name = "current_value", columnDefinition = "TEXT")
    private String currentValue;
    
    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = false;
    
    @Column(name = "is_encrypted", nullable = false)
    private Boolean isEncrypted = false; // 是否加密存储
    
    // 数据源配置
    @Enumerated(EnumType.STRING)
    @Column(name = "data_source_type", length = 30)
    private DataSourceType dataSourceType;
    
    @Column(name = "data_source_config", columnDefinition = "TEXT")
    private String dataSourceConfig; // 数据源配置（JSON格式）
    
    @Column(name = "data_file_path", length = 500)
    private String dataFilePath; // 数据文件路径
    
    @Column(name = "sql_query", columnDefinition = "TEXT")
    private String sqlQuery; // SQL查询语句
    
    @Column(name = "csv_column_name", length = 100)
    private String csvColumnName; // CSV列名
    
    @Column(name = "sharing_mode", length = 20)
    private String sharingMode = "UNIQUE"; // 数据共享模式：UNIQUE, SHARED, RANDOM
    
    // 生成规则配置
    @Column(name = "generation_rule", columnDefinition = "TEXT")
    private String generationRule; // 生成规则（JSON格式）
    
    @Column(name = "min_value")
    private String minValue; // 最小值
    
    @Column(name = "max_value")
    private String maxValue; // 最大值
    
    @Column(name = "pattern", length = 500)
    private String pattern; // 正则表达式模式
    
    @Column(name = "format", length = 100)
    private String format; // 格式化规则
    
    @Column(name = "prefix", length = 50)
    private String prefix; // 前缀
    
    @Column(name = "suffix", length = 50)
    private String suffix; // 后缀
    
    @Column(name = "string_length")
    private Integer stringLength; // 字符串长度
    
    @Column(name = "decimal_places")
    private Integer decimalPlaces; // 小数位数
    
    // 更新策略
    @Enumerated(EnumType.STRING)
    @Column(name = "update_strategy", length = 30)
    private UpdateStrategy updateStrategy = UpdateStrategy.ONCE;
    
    @Column(name = "update_frequency")
    private Integer updateFrequency; // 更新频率
    
    @Column(name = "update_condition", length = 500)
    private String updateCondition; // 更新条件
    
    // 验证配置
    @Column(name = "validation_rules", columnDefinition = "TEXT")
    private String validationRules; // 验证规则（JSON格式）
    
    @Column(name = "allowed_values", columnDefinition = "TEXT")
    private String allowedValues; // 允许的值列表（JSON格式）
    
    @Column(name = "forbidden_values", columnDefinition = "TEXT")
    private String forbiddenValues; // 禁止的值列表（JSON格式）
    
    // 依赖关系
    @Column(name = "dependent_variables", columnDefinition = "TEXT")
    private String dependentVariables; // 依赖变量（JSON格式）
    
    @Column(name = "dependency_expression", columnDefinition = "TEXT")
    private String dependencyExpression; // 依赖表达式
    
    // 扩展配置
    @Column(name = "custom_properties", columnDefinition = "TEXT")
    private String customProperties; // 自定义属性（JSON格式）
    
    @Column(length = 200)
    private String tags; // 标签
    
    @Column(length = 500)
    private String notes; // 备注
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 变量类型枚举
    public enum VariableType {
        CONSTANT("常量"),
        PARAMETER("参数"),
        ENVIRONMENT("环境变量"),
        RANDOM("随机值"),
        COUNTER("计数器"),
        UUID("UUID"),
        TIMESTAMP("时间戳"),
        FILE_DATA("文件数据"),
        DATABASE_DATA("数据库数据"),
        CALCULATED("计算值"),
        EXTRACTED("提取值"),
        USER_DEFINED("用户定义"),
        SYSTEM("系统变量");
        
        private final String description;
        
        VariableType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 数据类型枚举
    public enum DataType {
        STRING("字符串"),
        INTEGER("整数"),
        LONG("长整数"),
        DOUBLE("浮点数"),
        BOOLEAN("布尔值"),
        DATE("日期"),
        DATETIME("日期时间"),
        TIME("时间"),
        JSON("JSON对象"),
        XML("XML"),
        BINARY("二进制"),
        EMAIL("邮箱"),
        PHONE("电话号码"),
        URL("URL地址"),
        IP("IP地址"),
        UUID("UUID");
        
        private final String description;
        
        DataType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 变量作用域枚举
    public enum VariableScope {
        GLOBAL("全局"),
        SCENARIO("场景"),
        THREAD("线程"),
        ITERATION("迭代"),
        STEP("步骤");
        
        private final String description;
        
        VariableScope(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 数据源类型枚举
    public enum DataSourceType {
        STATIC("静态值"),
        CSV_FILE("CSV文件"),
        EXCEL_FILE("Excel文件"),
        JSON_FILE("JSON文件"),
        XML_FILE("XML文件"),
        DATABASE("数据库"),
        API_ENDPOINT("API接口"),
        RANDOM_GENERATOR("随机生成器"),
        CUSTOM_FUNCTION("自定义函数"),
        ENVIRONMENT_VAR("环境变量");
        
        private final String description;
        
        DataSourceType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 更新策略枚举
    public enum UpdateStrategy {
        ONCE("执行一次"),
        EACH_ITERATION("每次迭代"),
        EACH_REQUEST("每次请求"),
        EACH_THREAD("每个线程"),
        EACH_USER("每个用户"),
        CUSTOM_FREQUENCY("自定义频率"),
        CONDITION_BASED("基于条件");
        
        private final String description;
        
        UpdateStrategy(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    @JsonProperty("scenarioConfigId")
    public Long getScenarioConfigId() {
        if (scenarioConfigId != null) {
            return scenarioConfigId;
        }
        return scenarioConfig != null ? scenarioConfig.getId() : null;
    }
    
    @JsonProperty("scenarioConfigId")
    public void setScenarioConfigId(Long scenarioConfigId) {
        this.scenarioConfigId = scenarioConfigId;
        if (scenarioConfigId != null && scenarioConfigId > 0) {
            ScenarioConfig config = new ScenarioConfig();
            config.setId(scenarioConfigId);
            this.scenarioConfig = config;
        } else {
            this.scenarioConfig = null;
        }
    }

    public ScenarioConfig getScenarioConfig() {
        return scenarioConfig;
    }

    public void setScenarioConfig(ScenarioConfig scenarioConfig) {
        this.scenarioConfig = scenarioConfig;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public VariableType getType() {
        return type;
    }
    
    public void setType(VariableType type) {
        this.type = type;
    }
    
    public DataType getDataType() {
        return dataType;
    }
    
    public void setDataType(DataType dataType) {
        this.dataType = dataType;
    }
    
    public VariableScope getScope() {
        return scope;
    }
    
    public void setScope(VariableScope scope) {
        this.scope = scope;
    }
    
    public String getDefaultValue() {
        return defaultValue;
    }
    
    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }
    
    public String getCurrentValue() {
        return currentValue;
    }
    
    public void setCurrentValue(String currentValue) {
        this.currentValue = currentValue;
    }
    
    public Boolean getIsRequired() {
        return isRequired;
    }
    
    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }
    
    public Boolean getIsEncrypted() {
        return isEncrypted;
    }
    
    public void setIsEncrypted(Boolean isEncrypted) {
        this.isEncrypted = isEncrypted;
    }
    
    public DataSourceType getDataSourceType() {
        return dataSourceType;
    }
    
    public void setDataSourceType(DataSourceType dataSourceType) {
        this.dataSourceType = dataSourceType;
    }
    
    public String getDataSourceConfig() {
        return dataSourceConfig;
    }
    
    public void setDataSourceConfig(String dataSourceConfig) {
        this.dataSourceConfig = dataSourceConfig;
    }
    
    public String getDataFilePath() {
        return dataFilePath;
    }
    
    public void setDataFilePath(String dataFilePath) {
        this.dataFilePath = dataFilePath;
    }
    
    public String getSqlQuery() {
        return sqlQuery;
    }
    
    public void setSqlQuery(String sqlQuery) {
        this.sqlQuery = sqlQuery;
    }
    
    public String getCsvColumnName() {
        return csvColumnName;
    }
    
    public void setCsvColumnName(String csvColumnName) {
        this.csvColumnName = csvColumnName;
    }
    
    public String getSharingMode() {
        return sharingMode;
    }
    
    public void setSharingMode(String sharingMode) {
        this.sharingMode = sharingMode;
    }
    
    public String getGenerationRule() {
        return generationRule;
    }
    
    public void setGenerationRule(String generationRule) {
        this.generationRule = generationRule;
    }
    
    public String getMinValue() {
        return minValue;
    }
    
    public void setMinValue(String minValue) {
        this.minValue = minValue;
    }
    
    public String getMaxValue() {
        return maxValue;
    }
    
    public void setMaxValue(String maxValue) {
        this.maxValue = maxValue;
    }
    
    public String getPattern() {
        return pattern;
    }
    
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }
    
    public String getFormat() {
        return format;
    }
    
    public void setFormat(String format) {
        this.format = format;
    }
    
    public String getPrefix() {
        return prefix;
    }
    
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }
    
    public String getSuffix() {
        return suffix;
    }
    
    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }
    
    public Integer getStringLength() {
        return stringLength;
    }
    
    public void setStringLength(Integer stringLength) {
        this.stringLength = stringLength;
    }
    
    public Integer getDecimalPlaces() {
        return decimalPlaces;
    }
    
    public void setDecimalPlaces(Integer decimalPlaces) {
        this.decimalPlaces = decimalPlaces;
    }
    
    public UpdateStrategy getUpdateStrategy() {
        return updateStrategy;
    }
    
    public void setUpdateStrategy(UpdateStrategy updateStrategy) {
        this.updateStrategy = updateStrategy;
    }
    
    public Integer getUpdateFrequency() {
        return updateFrequency;
    }
    
    public void setUpdateFrequency(Integer updateFrequency) {
        this.updateFrequency = updateFrequency;
    }
    
    public String getUpdateCondition() {
        return updateCondition;
    }
    
    public void setUpdateCondition(String updateCondition) {
        this.updateCondition = updateCondition;
    }
    
    public String getValidationRules() {
        return validationRules;
    }
    
    public void setValidationRules(String validationRules) {
        this.validationRules = validationRules;
    }
    
    public String getAllowedValues() {
        return allowedValues;
    }
    
    public void setAllowedValues(String allowedValues) {
        this.allowedValues = allowedValues;
    }
    
    public String getForbiddenValues() {
        return forbiddenValues;
    }
    
    public void setForbiddenValues(String forbiddenValues) {
        this.forbiddenValues = forbiddenValues;
    }
    
    public String getDependentVariables() {
        return dependentVariables;
    }
    
    public void setDependentVariables(String dependentVariables) {
        this.dependentVariables = dependentVariables;
    }
    
    public String getDependencyExpression() {
        return dependencyExpression;
    }
    
    public void setDependencyExpression(String dependencyExpression) {
        this.dependencyExpression = dependencyExpression;
    }
    
    public String getCustomProperties() {
        return customProperties;
    }
    
    public void setCustomProperties(String customProperties) {
        this.customProperties = customProperties;
    }
    
    public String getTags() {
        return tags;
    }
    
    public void setTags(String tags) {
        this.tags = tags;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
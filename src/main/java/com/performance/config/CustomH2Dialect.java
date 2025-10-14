package com.performance.config;

import org.hibernate.dialect.H2Dialect;
import org.hibernate.dialect.function.StandardSQLFunction;
import org.hibernate.type.StandardBasicTypes;

/**
 * 自定义H2方言，注册STDDEV函数
 */
public class CustomH2Dialect extends H2Dialect {
    
    public CustomH2Dialect() {
        super();
        // 注册STDDEV函数，映射到H2数据库的STDDEV_SAMP函数
        registerFunction("stddev", new StandardSQLFunction("stddev_samp", StandardBasicTypes.DOUBLE));
    }
}
package com.performance.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.hibernate5.Hibernate5Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson配置类
 * 解决Hibernate懒加载代理对象序列化问题
 */
@Configuration
public class JacksonConfig {
    
    /**
     * 配置ObjectMapper，解决Hibernate懒加载代理对象序列化问题
     * @return 配置好的ObjectMapper实例
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // 禁用FAIL_ON_EMPTY_BEANS，避免序列化空对象时抛出异常
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        // 禁用WRITE_DATES_AS_TIMESTAMPS，确保日期以字符串格式序列化
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        
        // 注册Hibernate5Module，处理Hibernate懒加载代理对象
        Hibernate5Module hibernate5Module = new Hibernate5Module();
        // 配置为FORCE_LAZY_LOADING模式，强制加载懒加载属性
        hibernate5Module.configure(Hibernate5Module.Feature.FORCE_LAZY_LOADING, false);
        // 配置为SERIALIZE_IDENTIFIER_FOR_LAZY_NOT_LOADED_OBJECTS模式，序列化未加载对象的标识符
        hibernate5Module.configure(Hibernate5Module.Feature.SERIALIZE_IDENTIFIER_FOR_LAZY_NOT_LOADED_OBJECTS, true);
        // 配置为USE_TRANSIENT_ANNOTATION模式，使用@Transient注解
        hibernate5Module.configure(Hibernate5Module.Feature.USE_TRANSIENT_ANNOTATION, false);
        
        mapper.registerModule(hibernate5Module);
        
        // 注册JavaTimeModule，处理Java 8时间类型
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        // 设置LocalDateTime的序列化格式
        javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        // 设置LocalDateTime的反序列化格式
        javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        
        mapper.registerModule(javaTimeModule);
        
        return mapper;
    }
}
package com.performance.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.util.pattern.PathPatternParser;

/**
 * SpringFox WebMvc配置类
 * 解决Springfox 3.0.0与Spring Boot 2.6+版本兼容性问题
 * 特别是解决documentationPluginsBootstrapper bean启动时出现的空指针异常
 */
@Configuration
public class SpringFoxWebMvcConfig implements WebMvcConfigurer {
    
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // 使用AntPathMatcher而不是PathPatternParser来解决Springfox兼容性问题
        configurer.setPatternParser(null);
    }
}
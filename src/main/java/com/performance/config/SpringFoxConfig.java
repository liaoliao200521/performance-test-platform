package com.performance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * SpringFox配置类
 * 解决Springfox 3.0.0与Spring Boot 2.6+版本兼容性问题
 * 特别是解决documentationPluginsBootstrapper bean启动时出现的空指针异常
 */
@Configuration
@EnableSwagger2
public class SpringFoxConfig implements WebMvcConfigurer {
    
    @Bean
    public Docket api() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .produces(getAllConsumes())
                .consumes(getAllConsumes())
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.performance.controller"))
                .paths(PathSelectors.any())
                .build();
    }
    
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("性能测试平台 API文档")
                .description("基于Java的性能测试平台API接口文档")
                .version("1.0.0")
                .contact(new Contact("Performance Team", "https://github.com", "performance@example.com"))
                .license("Apache 2.0")
                .licenseUrl("http://www.apache.org/licenses/LICENSE-2.0.html")
                .build();
    }
    
    private Set<String> getAllConsumes() {
        Set<String> consumes = new HashSet<>();
        consumes.add("application/json");
        return consumes;
    }
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/springfox-swagger-ui/")
                .resourceChain(false);
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/")
                .resourceChain(false);
        registry.addResourceHandler("/swagger-ui.html")
                .addResourceLocations("classpath:/META-INF/resources/")
                .resourceChain(false);
    }
    
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 将根路径重定向到Swagger UI
        registry.addViewController("/").setViewName("redirect:/swagger-ui.html");
    }
}
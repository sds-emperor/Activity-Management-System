package com.example.evomanage.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.*;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.service.*;
import java.util.List;

/**
 * Swagger2 配置类
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public Docket apiDocket() {
        return new Docket(DocumentationType.SWAGGER_2)
                .apiInfo(apiInfo())
                .select()
                // 扫描 controller 包
                .apis(RequestHandlerSelectors.basePackage("com.example.evomanage.controller"))
                .paths(PathSelectors.any())
                .build()
                .pathMapping("/")
                .securitySchemes(List.of(apiKey())); // JWT 认证
    }

    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("环保志愿者活动管理系统 API 文档")
                .description("基于 Spring Boot + MyBatis + JWT + Swagger2 实现")
                .version("1.0.0")
                .build();
    }

    private ApiKey apiKey() {
        return new ApiKey("JWT", "Authorization", "header");
    }
}

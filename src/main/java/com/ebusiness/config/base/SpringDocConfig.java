package com.ebusiness.config.base;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfig {

    // 定义安全方案名称（如 "Authorization"）
    public final static String securityScheme = "Authorization";

    @Bean
    public OpenAPI customOpenAPI() {

        Components components = new Components()
            .addSecuritySchemes(securityScheme,
                new SecurityScheme()
                    .name(securityScheme)
                    .type(SecurityScheme.Type.HTTP)  // HTTP 协议授权
                    .scheme("bearer")                // 授权方案为 bearer
                    .bearerFormat("JWT")             // 令牌格式为 JWT（可选）
            );

        return new OpenAPI()
            // 1. 添加全局安全要求：所有接口默认需要授权
            .addSecurityItem(new SecurityRequirement().addList(securityScheme))
            // 2. 配置安全方案（定义授权类型为 Bearer Token）
            .components(components);
    }
}
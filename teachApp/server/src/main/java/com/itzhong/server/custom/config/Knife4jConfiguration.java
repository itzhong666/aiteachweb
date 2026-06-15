package com.itzhong.server.custom.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfiguration {

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI().info(
                new Info()
                        .title("后台管理系统API")
                        .version("1.0")
                        .description("后台管理系统API"));
    }

    @Bean
    public GroupedOpenApi studentAPI() {

        return GroupedOpenApi.builder().group("学生相关接口管理").
                pathsToMatch(
                        "/student/**"
                ).
                build();
    }

    @Bean
    public GroupedOpenApi teacherAPI() {

        return GroupedOpenApi.builder().group("教师相关接口管理").
                pathsToMatch(
                        "/teacher/**"
                ).
                build();
    }

    @Bean
    public GroupedOpenApi adminAPI() {

        return GroupedOpenApi.builder().group("管理员相关接口管理").
                pathsToMatch(
                        "/admin/**"
                ).build();
    }

    @Bean
    public GroupedOpenApi commonAPI() {

        return GroupedOpenApi.builder().group("共用相关接口管理").
                pathsToMatch(
                        "/common/**"
                ).build();
    }

}
package com.medicover360.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI mediCoverOpenApi() {
        return new OpenAPI().info(new Info()
                .title("MediCover360 API")
                .version("v1")
                .description("Multi-tenant Employee Insurance Management APIs"));
    }
}


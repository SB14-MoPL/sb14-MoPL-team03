package com.sprint.mopl.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI moplOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MoPL API")
                        .description("모두의 플리(MoPL) 백엔드 API")
                        .version("v1"));
    }
}

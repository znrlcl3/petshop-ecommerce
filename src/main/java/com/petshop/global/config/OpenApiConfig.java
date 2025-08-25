package com.petshop.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 최소한의 OpenAPI 설정
 */
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("펫샵 이커머스 API")
                        .description("반려동물 용품 쇼핑몰 API")
                        .version("1.0.0"));
    }
}
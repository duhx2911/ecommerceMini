package com.shopapi.ecommerceMini.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI shopApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ShopAPI")
                        .version("v1")
                        .description("REST API bán hàng: category, product, cart, order"));
    }
}


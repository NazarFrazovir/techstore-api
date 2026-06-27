package com.techstore.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI techStoreOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("TechStore API")
						.description("REST API for an online electronics store")
						.version("0.1.0"));
	}

}
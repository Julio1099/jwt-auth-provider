package com.julio.jwt_auth_provider;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class JwtAuthProviderApplication {

	public static void main(String[] args) {
		SpringApplication.run(JwtAuthProviderApplication.class, args);
	}

}

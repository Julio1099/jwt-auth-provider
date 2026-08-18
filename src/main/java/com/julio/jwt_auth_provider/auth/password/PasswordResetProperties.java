package com.julio.jwt_auth_provider.auth.password;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "app.password-reset")
public class PasswordResetProperties {

	@NotNull
	private Duration tokenExpiration = Duration.ofMinutes(30);

	@NotBlank
	private String url;

	public Duration getTokenExpiration() {
		return tokenExpiration;
	}

	public void setTokenExpiration(Duration tokenExpiration) {
		this.tokenExpiration = tokenExpiration;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}
}

package com.julio.jwt_auth_provider.auth;

import com.jayway.jsonpath.JsonPath;
import com.julio.jwt_auth_provider.auth.password.PasswordResetTokenRepository;
import com.julio.jwt_auth_provider.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordResetTokenRepository passwordResetTokenRepository;

	@BeforeEach
	void setUp() {
		passwordResetTokenRepository.deleteAll();
		userRepository.deleteAll();
	}

	@Test
	void registerCreatesUserAndReturnsJwt() throws Exception {
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Julio",
								  "email": "JULIO@example.com",
								  "password": "StrongPass123"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.user.email").value("julio@example.com"))
				.andExpect(jsonPath("$.user.role").value("USER"));

		assertThat(userRepository.findByEmail("julio@example.com")).isPresent();
	}

	@Test
	void loginReturnsTokenThatCanAccessCurrentUser() throws Exception {
		registerDefaultUser();

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "email": "julio@example.com",
								  "password": "StrongPass123"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andReturn();

		String token = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.accessToken");

		mockMvc.perform(get("/api/me")
						.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("julio@example.com"));
	}

	@Test
	void registerRejectsDuplicatedEmail() throws Exception {
		registerDefaultUser();

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Julio Duplicate",
								  "email": "julio@example.com",
								  "password": "StrongPass123"
								}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.message").value("Email is already registered"));
	}

	private void registerDefaultUser() throws Exception {
		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "Julio",
								  "email": "julio@example.com",
								  "password": "StrongPass123"
								}
								"""))
				.andExpect(status().isCreated());
	}
}

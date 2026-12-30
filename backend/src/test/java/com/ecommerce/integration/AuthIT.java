package com.ecommerce.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;

import com.ecommerce.user.entity.Role;
import com.jayway.jsonpath.JsonPath;

class AuthIT extends IntegrationTest {

	private static final String REGISTER = """
			{"firstName":"Lina","lastName":"Idrissi","email":"lina@test.ma","password":"motdepasse1",
			 "passwordConfirmation":"motdepasse1","role":"ADMIN"}""";

	@Test
	void registrationIsStoredThenLoginAndProfileWork() throws Exception {
		post("/api/auth/register", null, REGISTER).andExpect(status().isCreated())
				.andExpect(jsonPath("$.user.role").value("CUSTOMER"))
				.andExpect(jsonPath("$.user.passwordHash").doesNotExist());

		var user = userRepository.findByEmail("lina@test.ma").orElseThrow();
		assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);
		assertThat(user.getPasswordHash()).startsWith("$2").doesNotContain("motdepasse1");

		String body = post("/api/auth/login", null, "{\"email\":\"lina@test.ma\",\"password\":\"motdepasse1\"}")
				.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
		get("/api/auth/me", JsonPath.read(body, "$.token")).andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value("lina@test.ma"));
	}

	@Test
	void duplicateEmailIsRejected() throws Exception {
		post("/api/auth/register", null, REGISTER).andExpect(status().isCreated());
		post("/api/auth/register", null, REGISTER).andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"));
	}

	@Test
	void invalidFieldsAreReportedOneByOne() throws Exception {
		post("/api/auth/register", null, """
				{"firstName":"","lastName":"I","email":"pas-un-email","password":"court","passwordConfirmation":"court"}""")
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.firstName").exists())
				.andExpect(jsonPath("$.fieldErrors.email").exists())
				.andExpect(jsonPath("$.fieldErrors.password").exists());
	}

	@Test
	void wrongPasswordIsUnauthorized() throws Exception {
		customerToken("sara@test.ma");
		post("/api/auth/login", null, "{\"email\":\"sara@test.ma\",\"password\":\"faux\"}")
				.andExpect(status().isUnauthorized());
	}

	@Test
	void profileUpdateCannotChangeRole() throws Exception {
		String token = customerToken("sara@test.ma");
		call(HttpMethod.PUT, "/api/users/me", token, "{\"firstName\":\"Nora\",\"lastName\":\"B\",\"role\":\"ADMIN\"}")
				.andExpect(status().isOk()).andExpect(jsonPath("$.firstName").value("Nora"))
				.andExpect(jsonPath("$.role").value("CUSTOMER"));
	}
}

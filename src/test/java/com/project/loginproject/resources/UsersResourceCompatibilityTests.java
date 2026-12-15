package com.project.loginproject.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.lang.reflect.Method;
import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.project.loginproject.application.port.in.UsersOperations;
import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;
import com.project.loginproject.dto.AuthResponseDTO;
import com.project.loginproject.dto.LoginDto;
import com.project.loginproject.dto.SetAuthoritiesDTO;
import com.project.loginproject.dto.UserAccountRequestDTO;
import com.project.loginproject.dto.UserAccountResponseDTO;
import com.project.loginproject.security.JWTGenerator;
import com.project.loginproject.services.exceptions.EmptyFieldsException;
import com.project.loginproject.services.exceptions.ExistingEmailException;

class UsersResourceCompatibilityTests {

	@AfterEach
	void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	private UsersResource newResource(UsersOperations operations, AuthenticationManager authenticationManager) {
		return new UsersResource(authenticationManager, operations, jwtGenerator());
	}

	private JWTGenerator jwtGenerator() {
		return new JWTGenerator() {
			@Override
			public String generateToken(Authentication authentication) {
				return "token";
			}
		};
	}

	@Test
	@DisplayName("T-18 mantém os quatro mapeamentos HTTP observados")
	void T18_httpMappingsRemainCompatible() {
		assertEquals("/login/", UsersResource.class.getAnnotation(RequestMapping.class).value()[0]);

		List<Method> methods = List.of(UsersResource.class.getDeclaredMethods());
		assertEquals("signup", methods.stream().filter(method -> method.isAnnotationPresent(PostMapping.class))
				.filter(method -> List.of(method.getAnnotation(PostMapping.class).value()).contains("signup"))
				.findFirst().orElseThrow().getAnnotation(PostMapping.class).value()[0]);
		assertEquals("signin", methods.stream().filter(method -> method.isAnnotationPresent(PostMapping.class))
				.filter(method -> List.of(method.getAnnotation(PostMapping.class).value()).contains("signin"))
				.findFirst().orElseThrow().getAnnotation(PostMapping.class).value()[0]);
		assertEquals("{email}", methods.stream().filter(method -> method.isAnnotationPresent(GetMapping.class))
				.findFirst().orElseThrow().getAnnotation(GetMapping.class).value()[0]);
		assertEquals("authorities", methods.stream().filter(method -> method.isAnnotationPresent(PostMapping.class))
				.filter(method -> List.of(method.getAnnotation(PostMapping.class).value()).contains("authorities"))
				.findFirst().orElseThrow().getAnnotation(PostMapping.class).value()[0]);
	}

	@Test
	@DisplayName("T-01/T-07 cadastro retorna a mensagem de sucesso observada")
	void T01_T07_signupReturnsObservedSuccessBody() {
		StubUsersOperations operations = new StubUsersOperations();
		operations.emailExists = false;
		UserAccountRequestDTO request = validSignupRequest();

		ResponseEntity<String> response = newResource(operations, authentication -> authentication).insert(request);

		assertEquals(200, response.getStatusCode().value());
		assertEquals("User registered successfully", response.getBody());
		assertEquals(1, operations.saveCalls);
		assertEquals("user@example.test", operations.savedUser.getEmail());
	}

	@Test
	@DisplayName("T-01/T-07 cadastro rejeita campo vazio")
	void T01_T07_signupRejectsBlankEmail() {
		StubUsersOperations operations = new StubUsersOperations();
		UserAccountRequestDTO request = new UserAccountRequestDTO();
		request.setEmail("");

		assertThrows(EmptyFieldsException.class,
				() -> newResource(operations, authentication -> authentication).insert(request));

		assertEquals(0, operations.saveCalls);
	}

	@Test
	@DisplayName("T-01/T-07 cadastro rejeita e-mail já existente")
	void T01_T07_signupRejectsExistingEmail() {
		StubUsersOperations operations = new StubUsersOperations();
		operations.emailExists = true;

		assertThrows(ExistingEmailException.class,
				() -> newResource(operations, authentication -> authentication).insert(validSignupRequest()));

		assertEquals(0, operations.saveCalls);
	}

	@Test
	@DisplayName("T-01/T-07 autenticação delega ao AuthenticationManager e retorna JWT")
	void T01_T07_signinAuthenticatesAndReturnsToken() {
		StubUsersOperations operations = new StubUsersOperations();
		Authentication authentication = new UsernamePasswordAuthenticationToken("user@example.test", "password");
		AuthenticationManager authenticationManager = request -> authentication;
		LoginDto request = new LoginDto();
		request.setEmail("user@example.test");
		request.setPassword("password");

		ResponseEntity<AuthResponseDTO> response = newResource(operations, authenticationManager).login(request);

		assertEquals(200, response.getStatusCode().value());
		assertEquals("token", response.getBody().getAccessToken());
		assertEquals(authentication, SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	@DisplayName("T-01/T-07 consulta converte modelo para DTO de resposta")
	void T01_T07_getMapsModelToResponseDto() {
		StubUsersOperations operations = new StubUsersOperations();
		operations.userToFind = new UserAccount(1L, "Nome", "30", "user@example.test", "hash",
				List.of(new UserRole(2, "USER")));

		ResponseEntity<UserAccountResponseDTO> response = newResource(operations, authentication -> authentication)
				.RequestUsers("user@example.test");

		assertEquals(200, response.getStatusCode().value());
		assertEquals("user@example.test", response.getBody().getEmail());
		assertEquals("USER", response.getBody().getRoles().get(0).getName());
		assertEquals("user@example.test", operations.lastFoundEmail);
	}

	@Test
	@DisplayName("T-01/T-07 alteração de autoridade delega e retorna sucesso")
	void T01_T07_setAuthoritiesDelegatesToUseCase() {
		StubUsersOperations operations = new StubUsersOperations();
		SetAuthoritiesDTO request = new SetAuthoritiesDTO();
		request.setEmail("user@example.test");
		request.setRole("ADMIN");

		ResponseEntity<String> response = newResource(operations, authentication -> authentication)
				.setAuthorities(request);

		assertEquals(200, response.getStatusCode().value());
		assertEquals("Authority has been changed successfully", response.getBody());
		assertEquals("user@example.test", operations.authorityEmail);
		assertEquals("ADMIN", operations.authorityRole);
	}

	private UserAccountRequestDTO validSignupRequest() {
		UserAccountRequestDTO request = new UserAccountRequestDTO();
		request.setEmail("user@example.test");
		request.setName("Nome");
		request.setAge("30");
		request.setPassword("raw");
		return request;
	}

	private static class StubUsersOperations implements UsersOperations {

		private boolean emailExists;
		private int saveCalls;
		private UserAccount savedUser;
		private UserAccount userToFind;
		private String lastFoundEmail;
		private String authorityEmail;
		private String authorityRole;

		@Override
		public UserAccount findByEmail(String email) {
			lastFoundEmail = email;
			return userToFind;
		}

		@Override
		public UserAccount findByPassword(String password) {
			return null;
		}

		@Override
		public boolean nonNullFields(String value) {
			return value == null || value.isBlank();
		}

		@Override
		public Boolean existsByEmail(String email) {
			return emailExists;
		}

		@Override
		public UserAccount save(UserAccount user) {
			saveCalls++;
			savedUser = user;
			return user;
		}

		@Override
		public void setAuthorities(String email, String role) {
			authorityEmail = email;
			authorityRole = role;
		}

		@Override
		public UserRole saveRole(UserRole role) {
			return role;
		}
	}
}

package com.project.loginproject.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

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

	private UsersResource newResource(UsersOperations operations, AuthenticationManager authenticationManager,
			JWTGenerator jwtGenerator) {
		return new UsersResource(authenticationManager, operations, jwtGenerator);
	}

	@Test
	@DisplayName("T-01/T-07 cadastro retorna a mensagem de sucesso observada")
	void T01_T07_signupReturnsObservedSuccessBody() {
		UsersOperations operations = org.mockito.Mockito.mock(UsersOperations.class);
		UserAccountRequestDTO request = new UserAccountRequestDTO();
		request.setEmail("user@example.test");
		request.setName("Nome");
		request.setAge("30");
		request.setPassword("raw");
		when(operations.nonNullFields(any())).thenReturn(false);
		when(operations.existsByEmail("user@example.test")).thenReturn(false);

		ResponseEntity<String> response = newResource(operations,
				org.mockito.Mockito.mock(AuthenticationManager.class),
				org.mockito.Mockito.mock(JWTGenerator.class)).insert(request);

		assertEquals(200, response.getStatusCode().value());
		assertEquals("User registered successfully", response.getBody());
		verify(operations).save(any(UserAccount.class));
	}

	@Test
	@DisplayName("T-01/T-07 cadastro rejeita campo vazio")
	void T01_T07_signupRejectsBlankEmail() {
		UsersOperations operations = org.mockito.Mockito.mock(UsersOperations.class);
		UserAccountRequestDTO request = new UserAccountRequestDTO();
		request.setEmail("");
		when(operations.nonNullFields("")).thenReturn(true);

		org.junit.jupiter.api.Assertions.assertThrows(EmptyFieldsException.class,
				() -> newResource(operations, org.mockito.Mockito.mock(AuthenticationManager.class),
						org.mockito.Mockito.mock(JWTGenerator.class)).insert(request));

		verify(operations, org.mockito.Mockito.never()).save(any(UserAccount.class));
	}

	@Test
	@DisplayName("T-01/T-07 cadastro rejeita e-mail já existente")
	void T01_T07_signupRejectsExistingEmail() {
		UsersOperations operations = org.mockito.Mockito.mock(UsersOperations.class);
		UserAccountRequestDTO request = new UserAccountRequestDTO();
		request.setEmail("user@example.test");
		request.setName("Nome");
		request.setAge("30");
		request.setPassword("raw");
		when(operations.nonNullFields(any())).thenReturn(false);
		when(operations.existsByEmail("user@example.test")).thenReturn(true);

		org.junit.jupiter.api.Assertions.assertThrows(ExistingEmailException.class,
				() -> newResource(operations, org.mockito.Mockito.mock(AuthenticationManager.class),
						org.mockito.Mockito.mock(JWTGenerator.class)).insert(request));

		verify(operations, org.mockito.Mockito.never()).save(any(UserAccount.class));
	}

	@Test
	@DisplayName("T-01/T-07 autenticação delega ao AuthenticationManager e retorna JWT")
	void T01_T07_signinAuthenticatesAndReturnsToken() {
		UsersOperations operations = org.mockito.Mockito.mock(UsersOperations.class);
		AuthenticationManager authenticationManager = org.mockito.Mockito.mock(AuthenticationManager.class);
		JWTGenerator jwtGenerator = org.mockito.Mockito.mock(JWTGenerator.class);
		Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
		LoginDto request = new LoginDto();
		request.setEmail("user@example.test");
		request.setPassword("password");
		when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
				.thenReturn(authentication);
		when(jwtGenerator.generateToken(authentication)).thenReturn("token");

		ResponseEntity<AuthResponseDTO> response = newResource(operations, authenticationManager, jwtGenerator)
				.login(request);

		assertEquals(200, response.getStatusCode().value());
		assertEquals("token", response.getBody().getAccessToken());
		verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
		verify(jwtGenerator).generateToken(authentication);
	}

	@Test
	@DisplayName("T-01/T-07 consulta converte modelo para DTO de resposta")
	void T01_T07_getMapsModelToResponseDto() {
		UsersOperations operations = org.mockito.Mockito.mock(UsersOperations.class);
		UserAccount user = new UserAccount(1L, "Nome", "30", "user@example.test", "hash",
				java.util.List.of(new UserRole(2, "USER")));
		when(operations.findByEmail("user@example.test")).thenReturn(user);

		ResponseEntity<UserAccountResponseDTO> response = newResource(operations,
				org.mockito.Mockito.mock(AuthenticationManager.class),
				org.mockito.Mockito.mock(JWTGenerator.class)).RequestUsers("user@example.test");

		assertEquals(200, response.getStatusCode().value());
		assertEquals("user@example.test", response.getBody().getEmail());
		assertEquals("USER", response.getBody().getRoles().get(0).getName());
		verify(operations).findByEmail("user@example.test");
	}

	@Test
	@DisplayName("T-01/T-07 alteração de autoridade delega e retorna sucesso")
	void T01_T07_setAuthoritiesDelegatesToUseCase() {
		UsersOperations operations = org.mockito.Mockito.mock(UsersOperations.class);
		SetAuthoritiesDTO request = new SetAuthoritiesDTO();
		request.setEmail("user@example.test");
		request.setRole("ADMIN");

		ResponseEntity<String> response = newResource(operations,
				org.mockito.Mockito.mock(AuthenticationManager.class),
				org.mockito.Mockito.mock(JWTGenerator.class)).setAuthorities(request);

		assertEquals(200, response.getStatusCode().value());
		assertEquals("Authority has been changed successfully", response.getBody());
		verify(operations).setAuthorities("user@example.test", "ADMIN");
	}
}

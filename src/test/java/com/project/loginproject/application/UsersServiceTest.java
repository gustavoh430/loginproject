package com.project.loginproject.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.project.loginproject.application.ports.PasswordEncoderPort;
import com.project.loginproject.application.ports.RoleRepositoryPort;
import com.project.loginproject.application.ports.UserRepositoryPort;
import com.project.loginproject.domain.Role;
import com.project.loginproject.domain.Users;
import com.project.loginproject.services.exceptions.ResourceNotFoundException;

class UsersServiceTest {

	private UserRepositoryPort users;
	private RoleRepositoryPort roles;
	private PasswordEncoderPort encoder;
	private UsersService service;

	@BeforeEach
	void setUp() {
		users = mock(UserRepositoryPort.class);
		roles = mock(RoleRepositoryPort.class);
		encoder = mock(PasswordEncoderPort.class);
		service = new UsersService(users, roles, encoder);
	}

	@Test
	@DisplayName("CA-02.1 - cadastro codifica a senha e atribui o perfil USER")
	void cadastroMantemComportamentoExistente() {
		Users user = new Users();
		user.setPassword("teste123");

		when(encoder.encode("teste123")).thenReturn("hash");
		when(roles.findByName("USER")).thenReturn(new Role(2, "USER"));
		when(users.save(user)).thenReturn(user);

		assertEquals(user, service.save(user));
		assertEquals("hash", user.getPassword());
		assertEquals("USER", user.getRoles().get(0).getName());
		verify(users).save(user);
	}

	@Test
	@DisplayName("CA-02.1 - consulta por email continua disponível")
	void consultaPorEmail() {
		Users user = new Users();
		user.setEmail("user@example.com");
		when(users.findByEmail("user@example.com")).thenReturn(user);

		assertEquals("user@example.com", service.findByEmail("user@example.com").getEmail());
	}

	@Test
	@DisplayName("CA-02.1 - consulta por senha continua disponível")
	void consultaPorSenha() {
		Users user = new Users();
		user.setPassword("hash");
		when(users.findByPassword("hash")).thenReturn(user);

		assertEquals("hash", service.findByPassword("hash").getPassword());
	}

	@Test
	@DisplayName("CA-02.3 - usuário inexistente mantém ResourceNotFoundException")
	void usuarioInexistenteMantido() {
		when(users.findByEmail("missing@example.com")).thenReturn(null);

		assertThrows(ResourceNotFoundException.class,
				() -> service.findByEmail("missing@example.com"));
	}

	@Test
	@DisplayName("CA-02.1 - alteração de perfil substitui a lista por um único perfil")
	void alteracaoPerfilMantida() {
		Users user = new Users();
		Role admin = new Role(1, "ADMIN");

		when(users.findByEmail("admin@example.com")).thenReturn(user);
		when(roles.findByName("ADMIN")).thenReturn(admin);

		service.setAuthoritiesService("admin@example.com", "ADMIN");

		assertEquals(1, user.getRoles().size());
		assertEquals("ADMIN", user.getRoles().get(0).getName());
		verify(users).save(user);
	}

	@Test
	@DisplayName("CA-02.2 - o caso de uso não expõe funcionalidades novas")
	void nenhumaNovaFuncionalidadeExposta() {
		Set<String> metodosPermitidos = Set.of(
				"findByEmail",
				"findByPassword",
				"nonNullFields",
				"existsByEmail",
				"save",
				"setAuthoritiesService",
				"saveRole");

		Set<String> metodosDeclarados = Arrays.stream(UsersService.class.getDeclaredMethods())
				.map(Method::getName)
				.collect(Collectors.toSet());

		assertTrue(metodosPermitidos.containsAll(metodosDeclarados));
	}

	@Test
	@DisplayName("CA-02.3 - campos nulos e vazios preservam a validação existente")
	void camposVaziosMantidos() {
		assertTrue(service.nonNullFields(null));
		assertTrue(service.nonNullFields(""));
		assertTrue(service.nonNullFields(" "));
		assertFalse(service.nonNullFields("email"));
	}
}

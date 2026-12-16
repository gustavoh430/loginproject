package com.project.loginproject.application.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.loginproject.application.port.out.PasswordHashPort;
import com.project.loginproject.application.port.out.UserPersistencePort;
import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;

@ExtendWith(MockitoExtension.class)
class UsersUseCaseCompatibilityTests {

	@Mock
	private UserPersistencePort persistence;

	@Mock
	private PasswordHashPort passwordHash;

	@InjectMocks
	private UsersUseCase useCase;

	@Test
	@DisplayName("T-16 cadastro codifica a senha, atribui USER e salva")
	void T16_signupDelegatesObservedOperations() {
		UserAccount user = new UserAccount();
		user.setPassword("raw");
		UserRole role = new UserRole(2, "USER");
		when(passwordHash.encode("raw")).thenReturn("encoded");
		when(persistence.findRoleByName("USER")).thenReturn(Optional.of(role));
		when(persistence.save(user)).thenReturn(user);

		UserAccount saved = useCase.save(user);

		assertEquals("encoded", saved.getPassword());
		assertEquals(role, saved.getRoles().get(0));
		verify(passwordHash).encode("raw");
		verify(persistence).findRoleByName("USER");
		verify(persistence).save(user);
	}

	@Test
	@DisplayName("T-16 valida valores vazios, em branco e o primeiro valor não vazio")
	void T16_validatesBlankAndFirstNonBlankValues() {
		assertTrue(useCase.nonNullFields(""));
		assertTrue(useCase.nonNullFields(" "));
		assertFalse(useCase.nonNullFields("a"));
		assertFalse(useCase.nonNullFields("valor"));
	}

	@Test
	@DisplayName("T-16 delega verificação de e-mail")
	void T16_checksWhetherEmailExists() {
		when(persistence.existsByEmail("user@example.test")).thenReturn(true);

		assertTrue(useCase.existsByEmail("user@example.test"));
		verify(persistence).existsByEmail("user@example.test");
	}

	@Test
	@DisplayName("T-16 delega busca de usuário por e-mail")
	void T16_findsUserByEmail() {
		UserAccount user = new UserAccount();
		when(persistence.findByEmail("user@example.test")).thenReturn(user);

		assertEquals(user, useCase.findByEmail("user@example.test"));
		verify(persistence).findByEmail("user@example.test");
	}

	@Test
	@DisplayName("T-16 atribui papel e persiste usuário")
	void T16_changesUserAuthorities() {
		UserRole role = new UserRole(1, "ADMIN");
		UserAccount user = new UserAccount();
		when(persistence.findRoleByName("ADMIN")).thenReturn(Optional.of(role));
		when(persistence.findByEmail("user@example.test")).thenReturn(user);
		when(persistence.save(user)).thenReturn(user);

		useCase.setAuthorities("user@example.test", "ADMIN");

		assertEquals(role, user.getRoles().get(0));
		verify(persistence).save(user);
	}

	@Test
	@DisplayName("T-16 delega salvamento de papel")
	void T16_savesRole() {
		UserRole role = new UserRole(1, "ADMIN");
		when(persistence.saveRole(role)).thenReturn(role);

		assertEquals(role, useCase.saveRole(role));
		verify(persistence).saveRole(role);
	}

	@Test
	@DisplayName("T-16 delega busca de usuário pela senha")
	void T16_findsUserByPassword() {
		UserAccount user = new UserAccount();
		when(persistence.findByPassword("encoded")).thenReturn(user);

		assertEquals(user, useCase.findByPassword("encoded"));
		verify(persistence).findByPassword("encoded");
	}
}

package com.project.loginproject.adapters.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;
import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;
import com.project.loginproject.repositories.RolesRepository;
import com.project.loginproject.repositories.UsersRepository;

@ExtendWith(MockitoExtension.class)
class JpaUserPersistenceAdapterTests {

	@Mock
	private UsersRepository usersRepository;

	@Mock
	private RolesRepository rolesRepository;

	@InjectMocks
	private JpaUserPersistenceAdapter adapter;

	@Test
	@DisplayName("T-14 converte usuário e papéis da entidade para o modelo")
	void T14_findByEmailConvertsUserAndRoles() {
		Role role = new Role(2, "USER");
		Users entity = new Users();
		entity.setId(3L);
		entity.setName("Nome");
		entity.setAge("30");
		entity.setEmail("user@example.test");
		entity.setPassword("hash");
		entity.setRoles(List.of(role));
		when(usersRepository.findByEmail("user@example.test")).thenReturn(entity);

		UserAccount result = adapter.findByEmail("user@example.test");

		assertEquals(3L, result.getId());
		assertEquals("Nome", result.getName());
		assertEquals("30", result.getAge());
		assertEquals("user@example.test", result.getEmail());
		assertEquals("hash", result.getPassword());
		assertEquals(2, result.getRoles().get(0).getId());
		assertEquals("USER", result.getRoles().get(0).getName());
		verify(usersRepository).findByEmail("user@example.test");
	}

	@Test
	@DisplayName("T-14 delega busca por senha, verificação de e-mail e busca de papel")
	void T14_delegatesPasswordEmailAndRoleLookups() {
		Users entity = new Users();
		entity.setEmail("user@example.test");
		entity.setRoles(List.of());
		Role role = new Role(1, "ADMIN");
		when(usersRepository.findByPassword("hash")).thenReturn(entity);
		when(usersRepository.existsByEmail("user@example.test")).thenReturn(true);
		when(rolesRepository.findByName("ADMIN")).thenReturn(Optional.of(role));
		when(rolesRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

		assertEquals("user@example.test", adapter.findByPassword("hash").getEmail());
		assertTrue(adapter.existsByEmail("user@example.test"));
		assertEquals("ADMIN", adapter.findRoleByName("ADMIN").orElseThrow().getName());
		assertTrue(adapter.findRoleByName("UNKNOWN").isEmpty());

		verify(usersRepository).findByPassword("hash");
		verify(usersRepository).existsByEmail("user@example.test");
		verify(rolesRepository).findByName("ADMIN");
		verify(rolesRepository).findByName("UNKNOWN");
	}

	@Test
	@DisplayName("T-14 converte modelo para entidade ao salvar usuário")
	void T14_saveConvertsUserAndRoles() {
		Role role = new Role(2, "USER");
		when(rolesRepository.findByName("USER")).thenReturn(Optional.of(role));
		when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));

		UserAccount account = new UserAccount(3L, "Nome", "30", "user@example.test", "hash",
				List.of(new UserRole(2, "USER")));

		UserAccount result = adapter.save(account);

		assertEquals(3L, result.getId());
		assertEquals("user@example.test", result.getEmail());
		assertEquals("USER", result.getRoles().get(0).getName());
		verify(rolesRepository).findByName("USER");
		verify(usersRepository).save(any(Users.class));
	}

	@Test
	@DisplayName("T-14 salva papel e converte o resultado")
	void T14_saveRoleDelegatesAndConvertsResult() {
		when(rolesRepository.save(any(Role.class))).thenAnswer(invocation -> invocation.getArgument(0));

		UserRole result = adapter.saveRole(new UserRole(1, "ADMIN"));

		assertEquals(1, result.getId());
		assertEquals("ADMIN", result.getName());
		verify(rolesRepository).save(any(Role.class));
	}

	@Test
	@DisplayName("T-14 busca de usuário inexistente retorna null")
	void T14_missingEmailReturnsNull() {
		when(usersRepository.findByEmail("missing@example.test")).thenReturn(null);

		assertNull(adapter.findByEmail("missing@example.test"));
		verify(usersRepository).findByEmail("missing@example.test");
	}
}

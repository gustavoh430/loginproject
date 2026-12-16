package com.project.loginproject.adapters.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
	@DisplayName("T-14 busca usuário por e-mail e converte campos e papéis")
	void T14_findByEmailConvertsEntityToModel() {
		Users entity = userEntity();
		when(usersRepository.findByEmail("user@example.test")).thenReturn(entity);

		UserAccount result = adapter.findByEmail("user@example.test");

		assertEquals(7L, result.getId());
		assertEquals("Nome de teste", result.getName());
		assertEquals("30", result.getAge());
		assertEquals("user@example.test", result.getEmail());
		assertEquals("hash de teste", result.getPassword());
		assertEquals(List.of(new UserRole(2, "USER")), result.getRoles());
		verify(usersRepository).findByEmail("user@example.test");
	}

	@Test
	@DisplayName("T-14 busca usuário por senha e converte a entidade")
	void T14_findByPasswordDelegatesAndConvertsEntity() {
		Users entity = userEntity();
		when(usersRepository.findByPassword("hash de teste")).thenReturn(entity);

		UserAccount result = adapter.findByPassword("hash de teste");

		assertEquals("user@example.test", result.getEmail());
		assertEquals(List.of(new UserRole(2, "USER")), result.getRoles());
		verify(usersRepository).findByPassword("hash de teste");
	}

	@Test
	@DisplayName("T-14 delega a verificação de existência de e-mail")
	void T14_existsByEmailDelegatesToRepository() {
		when(usersRepository.existsByEmail("user@example.test")).thenReturn(true);

		assertTrue(adapter.existsByEmail("user@example.test"));

		when(usersRepository.existsByEmail("other@example.test")).thenReturn(false);
		assertFalse(adapter.existsByEmail("other@example.test"));
		verify(usersRepository).existsByEmail("user@example.test");
		verify(usersRepository).existsByEmail("other@example.test");
	}

	@Test
	@DisplayName("T-14 busca papel por nome e converte para o modelo")
	void T14_findRoleByNameConvertsEntityToModel() {
		when(rolesRepository.findByName("USER")).thenReturn(Optional.of(new Role(2, "USER")));

		assertEquals(Optional.of(new UserRole(2, "USER")), adapter.findRoleByName("USER"));

		when(rolesRepository.findByName("MISSING")).thenReturn(Optional.empty());
		assertEquals(Optional.empty(), adapter.findRoleByName("MISSING"));
		verify(rolesRepository).findByName("USER");
		verify(rolesRepository).findByName("MISSING");
	}

	@Test
	@DisplayName("T-14 converte usuário e papéis ao salvar")
	void T14_saveConvertsModelToEntityAndSavedEntityToModel() {
		Role role = new Role(2, "USER");
		when(rolesRepository.findByName("USER")).thenReturn(Optional.of(role));
		when(usersRepository.save(any(Users.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		UserAccount user = new UserAccount(7L, "Nome de teste", "30", "user@example.test",
				"hash de teste", List.of(new UserRole(2, "USER")));

		UserAccount result = adapter.save(user);

		ArgumentCaptor<Users> captor = ArgumentCaptor.forClass(Users.class);
		verify(usersRepository).save(captor.capture());
		Users savedEntity = captor.getValue();

		assertEquals(7L, savedEntity.getId());
		assertEquals("Nome de teste", savedEntity.getName());
		assertEquals("30", savedEntity.getAge());
		assertEquals("user@example.test", savedEntity.getEmail());
		assertEquals("hash de teste", savedEntity.getPassword());
		assertEquals(List.of(role), savedEntity.getRoles());
		assertEquals(user.getId(), result.getId());
		assertEquals(user.getEmail(), result.getEmail());
		assertEquals(List.of(new UserRole(2, "USER")), result.getRoles());
		verify(rolesRepository).findByName("USER");
	}

	@Test
	@DisplayName("T-14 converte papel ao salvá-lo")
	void T14_saveRoleConvertsModelToEntityAndBack() {
		when(rolesRepository.save(any(Role.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		UserRole result = adapter.saveRole(new UserRole(1, "ADMIN"));

		ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);
		verify(rolesRepository).save(captor.capture());
		assertEquals(1, captor.getValue().getId());
		assertEquals("ADMIN", captor.getValue().getName());
		assertEquals(new UserRole(1, "ADMIN"), result);
	}

	private Users userEntity() {
		Users entity = new Users();
		entity.setId(7L);
		entity.setName("Nome de teste");
		entity.setAge("30");
		entity.setEmail("user@example.test");
		entity.setPassword("hash de teste");
		entity.setRoles(List.of(new Role(2, "USER")));
		return entity;
	}
}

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

	@Test
	@DisplayName("T-14 converte entidade, usuário e múltiplos papéis para modelo")
	void T14_findByEmailConvertsUserAndRoles() {
		Role userRole = new Role(2, "USER");
		Role adminRole = new Role(1, "ADMIN");
		Users entity = new Users();
		entity.setId(7L);
		entity.setName("Nome");
		entity.setAge("30");
		entity.setEmail("user@example.test");
		entity.setPassword("hash");
		entity.setRoles(List.of(userRole, adminRole));
		when(usersRepository.findByEmail("user@example.test")).thenReturn(entity);

		UserAccount result = adapter().findByEmail("user@example.test");

		assertEquals(7L, result.getId());
		assertEquals("Nome", result.getName());
		assertEquals("30", result.getAge());
		assertEquals("user@example.test", result.getEmail());
		assertEquals("hash", result.getPassword());
		assertEquals(List.of("USER", "ADMIN"),
				result.getRoles().stream().map(UserRole::getName).toList());
		assertEquals(List.of(Integer.valueOf(2), Integer.valueOf(1)),
				result.getRoles().stream().map(UserRole::getId).toList());
		verify(usersRepository).findByEmail("user@example.test");
	}

	@Test
	@DisplayName("T-14 converte modelo para entidade e delega salvamento")
	void T14_saveConvertsModelAndDelegates() {
		Role role = new Role(2, "USER");
		when(rolesRepository.findByName("USER")).thenReturn(Optional.of(role));
		when(usersRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));
		UserAccount account = new UserAccount(7L, "Nome", "30", "user@example.test", "hash",
				List.of(new UserRole(2, "USER")));

		UserAccount result = adapter().save(account);

		ArgumentCaptor<Users> captor = ArgumentCaptor.forClass(Users.class);
		verify(usersRepository).save(captor.capture());
		assertEquals(7L, captor.getValue().getId());
		assertEquals("Nome", captor.getValue().getName());
		assertEquals("30", captor.getValue().getAge());
		assertEquals("user@example.test", captor.getValue().getEmail());
		assertEquals("hash", captor.getValue().getPassword());
		assertEquals(1, captor.getValue().getRoles().size());
		assertEquals(Integer.valueOf(2), captor.getValue().getRoles().get(0).getId());
		assertEquals("USER", captor.getValue().getRoles().get(0).getName());
		assertEquals(account.getEmail(), result.getEmail());
		assertEquals(List.of(Integer.valueOf(2)), result.getRoles().stream().map(UserRole::getId).toList());
		assertEquals(List.of("USER"), result.getRoles().stream().map(UserRole::getName).toList());
	}

	@Test
	@DisplayName("T-14 consulta e delega a busca de usuário por senha")
	void T14_findByPasswordDelegatesAndConvertsUser() {
		Users entity = new Users();
		entity.setEmail("user@example.test");
		entity.setPassword("hash");
		when(usersRepository.findByPassword("hash")).thenReturn(entity);

		UserAccount result = adapter().findByPassword("hash");

		assertEquals("user@example.test", result.getEmail());
		assertEquals("hash", result.getPassword());
		verify(usersRepository).findByPassword("hash");
	}

	@Test
	@DisplayName("T-14 consulta e delega a existência de e-mail")
	void T14_existsByEmailDelegatesResult() {
		when(usersRepository.existsByEmail("user@example.test")).thenReturn(true);
		when(usersRepository.existsByEmail("other@example.test")).thenReturn(false);

		assertTrue(adapter().existsByEmail("user@example.test"));
		assertFalse(adapter().existsByEmail("other@example.test"));
		verify(usersRepository).existsByEmail("user@example.test");
		verify(usersRepository).existsByEmail("other@example.test");
	}

	@Test
	@DisplayName("T-14 converte papel e delega busca e salvamento ao repositório")
	void T14_roleOperationsConvertAndDelegate() {
		Role role = new Role(1, "ADMIN");
		when(rolesRepository.findByName("ADMIN")).thenReturn(Optional.of(role));
		when(rolesRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());
		when(rolesRepository.save(any(Role.class))).thenAnswer(invocation -> invocation.getArgument(0));

		UserRole found = adapter().findRoleByName("ADMIN").orElseThrow();
		assertEquals(Integer.valueOf(1), found.getId());
		assertEquals("ADMIN", found.getName());
		assertTrue(adapter().findRoleByName("UNKNOWN").isEmpty());

		UserRole saved = adapter().saveRole(new UserRole(1, "ADMIN"));

		assertEquals(Integer.valueOf(1), saved.getId());
		assertEquals("ADMIN", saved.getName());

		ArgumentCaptor<Role> captor = ArgumentCaptor.forClass(Role.class);
		verify(rolesRepository).save(captor.capture());
		assertEquals(Integer.valueOf(1), captor.getValue().getId());
		assertEquals("ADMIN", captor.getValue().getName());
		verify(rolesRepository).findByName("ADMIN");
		verify(rolesRepository).findByName("UNKNOWN");
	}

	private JpaUserPersistenceAdapter adapter() {
		return new JpaUserPersistenceAdapter(usersRepository, rolesRepository);
	}
}

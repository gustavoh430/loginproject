package com.project.loginproject.adapters.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
	@DisplayName("T-04 busca e converte usuário e papel")
	void T04_findByEmailConvertsPersistenceResult() {
		Users entity = new Users();
		entity.setEmail("user@example.test");
		entity.setName("Nome");
		entity.setAge("30");
		entity.setPassword("hash");
		entity.setRoles(List.of(new Role(2, "USER")));
		when(usersRepository.findByEmail("user@example.test")).thenReturn(entity);

		UserAccount result = adapter.findByEmail("user@example.test");

		assertEquals("user@example.test", result.getEmail());
		assertEquals("Nome", result.getName());
		assertEquals("30", result.getAge());
		assertEquals("hash", result.getPassword());
		assertEquals("USER", result.getRoles().get(0).getName());
	}

	@Test
	@DisplayName("T-04 salva usuário convertendo o modelo para entidade")
	void T04_saveConvertsModelAndDelegatesToRepository() {
		UserAccount model = new UserAccount();
		model.setEmail("user@example.test");
		model.setRoles(List.of(new com.project.loginproject.domain.model.UserRole(2, "USER")));

		Users saved = new Users();
		saved.setEmail("user@example.test");
		when(usersRepository.save(any(Users.class))).thenReturn(saved);

		UserAccount result = adapter.save(model);

		assertEquals("user@example.test", result.getEmail());
		verify(usersRepository).save(any(Users.class));
	}

	@Test
	@DisplayName("T-04 busca papel por nome e converte o resultado")
	void T04_findRoleByNameConvertsRole() {
		when(rolesRepository.findByName("ADMIN")).thenReturn(Optional.of(new Role(1, "ADMIN")));

		assertEquals("ADMIN", adapter.findRoleByName("ADMIN").orElseThrow().getName());
	}

	@Test
	@DisplayName("T-04 delega verificação de e-mail ao repositório")
	void T04_existsByEmailDelegatesToRepository() {
		when(usersRepository.existsByEmail("user@example.test")).thenReturn(true);

		assertEquals(Boolean.TRUE, adapter.existsByEmail("user@example.test"));
		verify(usersRepository).existsByEmail("user@example.test");
	}
}

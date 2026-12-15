package com.project.loginproject.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserAccountTests {

	@Test
	@DisplayName("T-02 representa os campos usados pelo fluxo de usuário")
	void T02_userFieldsAndRolesAreAvailable() {
		UserRole role = new UserRole(2, "USER");
		List<UserRole> roles = new ArrayList<>(List.of(role));
		UserAccount user = new UserAccount(4L, "Nome", "30", "user@example.test", "hash", roles);

		assertEquals(4L, user.getId());
		assertEquals("Nome", user.getName());
		assertEquals("30", user.getAge());
		assertEquals("user@example.test", user.getEmail());
		assertEquals("hash", user.getPassword());
		assertEquals(List.of(role), user.getRoles());
		assertNotSame(roles, user.getRoles());
	}

	@Test
	@DisplayName("T-12 domínio representa papéis por UserRole sem tipos de entidade")
	void T12_domainModelContainsOnlyCoreTypes() throws NoSuchFieldException {
		Field rolesField = UserAccount.class.getDeclaredField("roles");
		ParameterizedType rolesType = (ParameterizedType) rolesField.getGenericType();

		assertEquals(UserRole.class, rolesType.getActualTypeArguments()[0]);
		assertTrue(List.of(UserAccount.class.getDeclaredFields()).stream()
				.noneMatch(field -> field.getType().getName().startsWith("com.project.loginproject.entities.")));
	}
}

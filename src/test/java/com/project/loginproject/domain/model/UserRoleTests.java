package com.project.loginproject.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserRoleTests {

	private static final String USER_ROLE_CLASS = "com.project.loginproject.domain.model.UserRole";

	private Object newRole(Integer id, String name) throws ReflectiveOperationException {
		Class<?> roleClass = Class.forName(USER_ROLE_CLASS);
		Constructor<?> constructor = roleClass.getConstructor(Integer.class, String.class);
		return constructor.newInstance(id, name);
	}

	private Object getRoleProperty(Object role, String property) throws ReflectiveOperationException {
		Method getter = role.getClass().getMethod("get" + property);
		return getter.invoke(role);
	}

	@Test
	@DisplayName("TA-03 / T-02 representa id e nome do papel")
	void TA03_T02_roleFieldsAreAvailable() throws ReflectiveOperationException {
		Object role = newRole(1, "ADMIN");

		assertEquals(1, getRoleProperty(role, "Id"));
		assertEquals("ADMIN", getRoleProperty(role, "Name"));
	}

	@Test
	@DisplayName("TA-01 / T-14 compara papéis por id e nome")
	void TA01_T14_rolesWithSameValuesAreEqual() throws ReflectiveOperationException {
		Object first = newRole(2, "USER");
		Object sameValues = newRole(2, "USER");
		Object differentId = newRole(3, "USER");
		Object differentName = newRole(2, "ADMIN");

		assertEquals(first, sameValues);
		assertEquals(first.hashCode(), sameValues.hashCode());
		assertNotEquals(first, differentId);
		assertNotEquals(first, differentName);
		assertNotEquals(first, null);
	}

	@Test
	@DisplayName("TA-02 / T-14 trata identidade e campos nulos")
	void TA02_T14_roleEqualityHandlesIdentityAndNullValues() throws ReflectiveOperationException {
		Object role = newRole(null, null);
		Object sameNullValues = newRole(null, null);
		Object differentId = newRole(1, null);
		Object differentName = newRole(null, "USER");

		assertEquals(role, role);
		assertEquals(role, sameNullValues);
		assertEquals(role.hashCode(), sameNullValues.hashCode());
		assertNotEquals(role, null);
		assertNotEquals(role, differentId);
		assertNotEquals(role, differentName);
	}
}

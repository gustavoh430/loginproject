package com.project.loginproject.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class UserRoleTests {

	@Test
	@DisplayName("T-02 representa id e nome do papel")
	void T02_roleFieldsAreAvailable() {
		UserRole role = new UserRole(1, "ADMIN");

		assertEquals(1, role.getId());
		assertEquals("ADMIN", role.getName());
	}

	@Test
	@DisplayName("T-14 compara papéis por id e nome")
	void T14_rolesWithSameValuesAreEqual() {
		UserRole first = new UserRole(2, "USER");
		UserRole sameValues = new UserRole(2, "USER");
		UserRole differentId = new UserRole(3, "USER");
		UserRole differentName = new UserRole(2, "ADMIN");

		assertEquals(first, sameValues);
		assertEquals(first.hashCode(), sameValues.hashCode());
		assertNotEquals(first, differentId);
		assertNotEquals(first, differentName);
		assertNotEquals(first, null);
	}
}

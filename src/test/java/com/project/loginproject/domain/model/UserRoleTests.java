package com.project.loginproject.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}

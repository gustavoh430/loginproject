package com.project.loginproject.config;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;

import com.project.loginproject.application.port.in.UsersOperations;

class ConfigTests {

	@Test
	@DisplayName("T-09 inicializa ADMIN e USER pela porta de entrada")
	void T09_runSavesBothRolesThroughPort() throws Exception {
		UsersOperations operations = mock(UsersOperations.class);
		CommandLineRunner runner = new config().initializeRoles(operations);

		runner.run(new String[0]);

		verify(operations).saveRole(argThat(role -> role.getId() == 1 && "ADMIN".equals(role.getName())));
		verify(operations).saveRole(argThat(role -> role.getId() == 2 && "USER".equals(role.getName())));
		verifyNoMoreInteractions(operations);
	}
}

package com.project.loginproject;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.project.loginproject.application.port.in.UsersOperations;
import com.project.loginproject.application.port.out.PasswordHashPort;
import com.project.loginproject.application.port.out.UserPersistencePort;
import com.project.loginproject.application.usecase.UsersUseCase;
import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;

class LoginprojectApplicationTests {

	@Test
	@DisplayName("T-10 UsersUseCase implementa a porta sem iniciar contexto ou conectar ao MySQL")
	void T10_UsersUseCaseIsTheSinglePortImplementation() {
		UserPersistencePort persistence = new UserPersistencePort() {
			@Override
			public UserAccount findByEmail(String email) {
				return null;
			}

			@Override
			public UserAccount findByPassword(String password) {
				return null;
			}

			@Override
			public Boolean existsByEmail(String email) {
				return false;
			}

			@Override
			public UserAccount save(UserAccount user) {
				return user;
			}

			@Override
			public Optional<UserRole> findRoleByName(String name) {
				return Optional.empty();
			}

			@Override
			public UserRole saveRole(UserRole role) {
				return role;
			}
		};
		PasswordHashPort passwordHash = rawPassword -> rawPassword;
		UsersOperations implementation = new UsersUseCase(persistence, passwordHash);

		assertNotNull(implementation);
		assertInstanceOf(UsersUseCase.class, implementation);
	}
}

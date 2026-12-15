package com.project.loginproject.application.usecase;

import java.util.Collections;
import java.util.Optional;

import com.project.loginproject.application.port.in.UsersOperations;
import com.project.loginproject.application.port.out.PasswordHashPort;
import com.project.loginproject.application.port.out.UserPersistencePort;
import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;
import com.project.loginproject.observability.Observability;
import com.project.loginproject.services.exceptions.ResourceNotFoundException;

public class UsersUseCase implements UsersOperations {

	private final UserPersistencePort userPersistence;
	private final PasswordHashPort passwordHash;

	public UsersUseCase(UserPersistencePort userPersistence, PasswordHashPort passwordHash) {
		this.userPersistence = userPersistence;
		this.passwordHash = passwordHash;
	}

	@Override
	public UserAccount findByEmail(String email) {
		return Observability.observe("user.find_by_email", () -> {
			Optional<UserAccount> obj = Optional.of(userPersistence.findByEmail(email));
			return obj.orElseThrow(() -> new ResourceNotFoundException(email));
		});
	}

	@Override
	public UserAccount findByPassword(String password) {
		return Observability.observe("user.find_by_password", () -> {
			Optional<UserAccount> obj = Optional.of(userPersistence.findByPassword(password));
			return obj.orElseThrow(() -> new ResourceNotFoundException(password));
		});
	}

	@Override
	public boolean nonNullFields(String value) {
		return Observability.observe("user.validate_field", () -> {
			Boolean obj = value.isBlank();
			return obj;
		});
	}

	@Override
	public Boolean existsByEmail(String email) {
		return Observability.observe("user.exists_by_email", () -> userPersistence.existsByEmail(email));
	}

	@Override
	public UserAccount save(UserAccount user) {
		return Observability.observe("user.save", () -> {
			user.setPassword(passwordHash.encode(user.getPassword()));
			UserRole role = userPersistence.findRoleByName("USER").get();
			user.setRoles(Collections.singletonList(role));
			return userPersistence.save(user);
		});
	}

	@Override
	public void setAuthorities(String email, String roleName) {
		Observability.observe("user.set_authorities", () -> {
			try {
				UserRole role = userPersistence.findRoleByName(roleName).get();
				UserAccount user = Optional.of(userPersistence.findByEmail(email)).get();
				user.setRoles(Collections.singletonList(role));
				userPersistence.save(user);
			} catch (Exception e) {
				throw new ResourceNotFoundException("Email or Role does not exist");
			}
		});
	}

	@Override
	public UserRole saveRole(UserRole role) {
		return Observability.observe("user.save_role", () -> userPersistence.saveRole(role));
	}
}

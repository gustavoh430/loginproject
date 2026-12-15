package com.project.loginproject.application.port.out;

import java.util.Optional;

import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;

public interface UserPersistencePort {

	UserAccount findByEmail(String email);

	UserAccount findByPassword(String password);

	Boolean existsByEmail(String email);

	UserAccount save(UserAccount user);

	Optional<UserRole> findRoleByName(String name);

	UserRole saveRole(UserRole role);
}

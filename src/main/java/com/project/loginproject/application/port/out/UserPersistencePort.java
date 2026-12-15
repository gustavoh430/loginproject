package com.project.loginproject.application.port.out;

import java.util.Optional;

import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;

public interface UserPersistencePort {

	Users findByEmail(String email);

	Users findByPassword(String password);

	Boolean existsByEmail(String email);

	Users save(Users user);

	Optional<Role> findRoleByName(String name);

	Role saveRole(Role role);
}

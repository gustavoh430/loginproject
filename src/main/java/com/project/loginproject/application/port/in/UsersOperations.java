package com.project.loginproject.application.port.in;

import com.project.loginproject.dto.SetAuthoritiesDTO;
import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;

public interface UsersOperations {

	Users findByEmail(String email);

	Users findByPassword(String password);

	boolean nonNullFields(String users);

	Boolean existsByEmail(String username);

	Users save(Users user);

	void SetAuthoritiesService(SetAuthoritiesDTO authorities);

	Role saveRole(Role roles);
}

package com.project.loginproject.application.port.in;

import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;

public interface UsersOperations {

	UserAccount findByEmail(String email);

	UserAccount findByPassword(String password);

	boolean nonNullFields(String value);

	Boolean existsByEmail(String email);

	UserAccount save(UserAccount user);

	void setAuthorities(String email, String role);

	UserRole saveRole(UserRole role);
}

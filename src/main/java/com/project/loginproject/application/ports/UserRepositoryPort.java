package com.project.loginproject.application.ports;

import com.project.loginproject.domain.Users;

public interface UserRepositoryPort {

	Users findByEmail(String email);

	Users findByPassword(String password);

	boolean existsByEmail(String email);

	Users save(Users user);
}

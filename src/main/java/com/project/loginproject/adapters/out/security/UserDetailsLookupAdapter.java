package com.project.loginproject.adapters.out.security;

import org.springframework.stereotype.Repository;

import com.project.loginproject.application.port.out.UserDetailsLookupPort;
import com.project.loginproject.entities.Users;
import com.project.loginproject.repositories.UsersRepository;

@Repository
public class UserDetailsLookupAdapter implements UserDetailsLookupPort {

	private final UsersRepository usersRepository;

	public UserDetailsLookupAdapter(UsersRepository usersRepository) {
		this.usersRepository = usersRepository;
	}

	@Override
	public Users findByEmail(String email) {
		return usersRepository.findByEmail(email);
	}
}

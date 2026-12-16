package com.project.loginproject.adapters.out.security;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.project.loginproject.application.port.out.UserDetailsLookupPort;
import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;
import com.project.loginproject.entities.Users;
import com.project.loginproject.observability.Observability;
import com.project.loginproject.repositories.UsersRepository;

@Repository
public class UserDetailsLookupAdapter implements UserDetailsLookupPort {

	private final UsersRepository usersRepository;

	public UserDetailsLookupAdapter(UsersRepository usersRepository) {
		this.usersRepository = usersRepository;
	}

	@Override
	public UserAccount findByEmail(String email) {
		return Observability.observe("persistence.user_details.find_by_email", () -> {
			Users entity = usersRepository.findByEmail(email);
			if (entity == null) {
				return null;
			}

			List<UserRole> roles = entity.getRoles().stream()
					.map(role -> new UserRole(role.getId(), role.getName()))
					.collect(Collectors.toList());

			return new UserAccount(entity.getId(), entity.getName(), entity.getAge(), entity.getEmail(),
					entity.getPassword(), roles);
		});
	}
}

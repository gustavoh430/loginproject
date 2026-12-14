package com.project.loginproject.security;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

import com.project.loginproject.application.ports.UserRepositoryPort;
import com.project.loginproject.domain.Role;
import com.project.loginproject.domain.Users;

import jakarta.transaction.Transactional;

@Repository
@Transactional
public class ImpUserDetailsService implements UserDetailsService {

	private final UserRepositoryPort userRepository;

	public ImpUserDetailsService(UserRepositoryPort userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
		Users usuario = userRepository.findByEmail(login);
		if (usuario == null) {
			throw new UsernameNotFoundException("Usuario não encontrado!");
	}

		Set<GrantedAuthority> grantedAuthorities = new HashSet<>();
		if (usuario.getRoles() != null) {
			for (Role role : usuario.getRoles()) {
				grantedAuthorities.add(new SimpleGrantedAuthority(role.getName()));
			}
		}

		return new User(usuario.getEmail(), usuario.getPassword(), true, true, true, true,
				grantedAuthorities);
	}
}

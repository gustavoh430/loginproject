package com.project.loginproject.security;

import com.project.loginproject.application.port.out.UserDetailsLookupPort;
import com.project.loginproject.entities.Role;
import com.project.loginproject.entities.Users;

import jakarta.transaction.Transactional;

import java.util.HashSet;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public class ImpUserDetailsService implements UserDetailsService {

	private final UserDetailsLookupPort userDetailsLookup;

	public ImpUserDetailsService(UserDetailsLookupPort userDetailsLookup) {
		this.userDetailsLookup = userDetailsLookup;
	}

	@SuppressWarnings("unused")
	@Override
	public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
		Users usuario = userDetailsLookup.findByEmail(login);

		Set<GrantedAuthority> grantedAuthorities = new HashSet<>();
		for (Role role : usuario.getRoles()) {
			grantedAuthorities.add(new SimpleGrantedAuthority(role.getName()));
		}

		if (usuario == null) {
			throw new UsernameNotFoundException("Usuario não encontrado!");
		}
		return new User(usuario.getEmail(), usuario.getPassword(), true, true, true, true, grantedAuthorities);
	}
}

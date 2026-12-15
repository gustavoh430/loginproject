package com.project.loginproject.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.project.loginproject.application.port.out.UserDetailsLookupPort;
import com.project.loginproject.domain.model.UserAccount;
import com.project.loginproject.domain.model.UserRole;

class ImpUserDetailsServiceTests {

	@Test
	@DisplayName("T-08 consulta a porta e converte usuário e autoridade para Spring Security")
	void T08_loadUserConvertsCoreModel() {
		UserDetailsLookupPort lookup = org.mockito.Mockito.mock(UserDetailsLookupPort.class);
		UserAccount account = new UserAccount(1L, "Nome", "30", "user@example.test", "hash",
				List.of(new UserRole(2, "USER")));
		when(lookup.findByEmail("user@example.test")).thenReturn(account);
		ImpUserDetailsService service = new ImpUserDetailsService(lookup);

		org.springframework.security.core.userdetails.UserDetails result =
				service.loadUserByUsername("user@example.test");

		assertEquals("user@example.test", result.getUsername());
		assertEquals("hash", result.getPassword());
		assertEquals("USER", result.getAuthorities().iterator().next().getAuthority());
		verify(lookup).findByEmail("user@example.test");
	}
}

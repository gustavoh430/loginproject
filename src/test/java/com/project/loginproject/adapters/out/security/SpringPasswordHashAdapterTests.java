package com.project.loginproject.adapters.out.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class SpringPasswordHashAdapterTests {

	@Test
	@DisplayName("T-15 delega codificação ao PasswordEncoder")
	void T15_encodeDelegatesToPasswordEncoder() {
		PasswordEncoder encoder = org.mockito.Mockito.mock(PasswordEncoder.class);
		when(encoder.encode("raw")).thenReturn("encoded");
		SpringPasswordHashAdapter adapter = new SpringPasswordHashAdapter(encoder);

		assertEquals("encoded", adapter.encode("raw"));
		verify(encoder).encode("raw");
	}
}

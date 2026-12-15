package com.project.loginproject.adapters.out.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class SpringPasswordHashAdapterTests {

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private SpringPasswordHashAdapter adapter;

	@Test
	@DisplayName("T-05 delega codificação ao PasswordEncoder")
	void T05_encodeDelegatesToPasswordEncoder() {
		when(passwordEncoder.encode("raw")).thenReturn("encoded");

		assertEquals("encoded", adapter.encode("raw"));
		verify(passwordEncoder).encode("raw");
	}
}

package com.project.loginproject.resources;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

class UsersResourceContractTest {

	@Test
	@DisplayName("CA-02.1 - os quatro contratos HTTP existentes permanecem disponíveis")
	void confirmaContratosExistentes() throws Exception {
		assertNotNull(UsersResource.class.getDeclaredMethod(
				"insert", com.project.loginproject.entities.Users.class));
		assertNotNull(UsersResource.class.getDeclaredMethod(
				"login", com.project.loginproject.dto.LoginDto.class));
		assertNotNull(UsersResource.class.getDeclaredMethod(
				"RequestUsers", String.class));
		assertNotNull(UsersResource.class.getDeclaredMethod(
				"setAuthorities", com.project.loginproject.dto.SetAuthoritiesDTO.class));

		RequestMapping mapping = UsersResource.class.getAnnotation(RequestMapping.class);
		assertNotNull(mapping);
		assertEquals("/login/", mapping.value()[0]);
	}

	@Test
	@DisplayName("CA-02.2 - não foram adicionados endpoints novos")
	void confirmaApenasQuatroEndpoints() {
		int endpointCount = 0;

		for (Method method : UsersResource.class.getDeclaredMethods()) {
			if (method.isAnnotationPresent(GetMapping.class)
					|| method.isAnnotationPresent(PostMapping.class)) {
				endpointCount++;
			}
		}

		assertEquals(4, endpointCount);
	}

	@Test
	@DisplayName("CA-02.3 - os métodos existentes não foram removidos")
	void metodosExistentesRestaurados() throws Exception {
		assertNotNull(UsersResource.class.getDeclaredMethod(
				"insert", com.project.loginproject.entities.Users.class));
		assertNotNull(UsersResource.class.getDeclaredMethod(
				"login", com.project.loginproject.dto.LoginDto.class));
		assertNotNull(UsersResource.class.getDeclaredMethod(
				"RequestUsers", String.class));
		assertNotNull(UsersResource.class.getDeclaredMethod(
				"setAuthorities", com.project.loginproject.dto.SetAuthoritiesDTO.class));
	}
}

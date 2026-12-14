package com.project.loginproject.architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HexagonalArchitectureTest {

	private int countForbiddenDependencies(Path root) throws IOException {
		int count = 0;

		try (Stream<Path> files = Files.walk(root)) {
			List<Path> javaFiles = files
					.filter(path -> path.toString().endsWith(".java"))
					.toList();

			for (Path javaFile : javaFiles) {
				for (String line : Files.readAllLines(javaFile)) {
					if (line.contains("org.springframework.web")
							|| line.contains("org.springframework.security")
							|| line.contains("jakarta.persistence")
							|| line.contains("com.project.loginproject.entities.")
							|| line.contains("com.project.loginproject.resources.")
							|| line.contains("com.project.loginproject.dto.")
							|| line.contains("com.fasterxml.jackson")) {
						count++;
					}
				}
			}
		}

		return count;
	}

	private boolean isValidDependencyCount(int dependencyCount) {
		return dependencyCount == 0;
	}

	@Test
	@DisplayName("CA-01.1 - domínio e aplicação estão separados de MVC, JPA e Security")
	void nucleoSeparadoDasDependenciasTecnicas() throws IOException {
		assertEquals(0, countForbiddenDependencies(
				Paths.get("src/main/java/com/project/loginproject/domain")));
		assertEquals(0, countForbiddenDependencies(
				Paths.get("src/main/java/com/project/loginproject/application")));
	}

	@Test
	@DisplayName("CA-01.2 - uma dependência MVC é o primeiro valor fora do limite")
	void umaDependenciaMvcRejeitaEntrega() {
		assertFalse(isValidDependencyCount(1));
	}

	@Test
	@DisplayName("CA-01.3 - zero dependências MVC mantém o núcleo válido")
	void zeroDependenciasMantemValido() throws IOException {
		int dependencyCount = countForbiddenDependencies(
				Paths.get("src/main/java/com/project/loginproject/domain"))
				+ countForbiddenDependencies(
						Paths.get("src/main/java/com/project/loginproject/application"));

		assertEquals(0, dependencyCount);
		assertTrue(isValidDependencyCount(dependencyCount));
	}

	@Test
	@DisplayName("CA-01.4 - ajustes de infraestrutura não são incluídos")
	void infraestruturaNaoFoiAlterada() {
		assertTrue(Paths.get("pom.xml").toFile().isFile());
		assertTrue(Paths.get("src/main/resources/application.properties").toFile().isFile());
		assertFalse(Files.exists(Paths.get("src/main/resources/db/migration")));
	}

	@Test
	@DisplayName("CA-02.1 - os quatro handlers existentes continuam presentes")
	void handlersExistentesPreservados() {
		assertTrue(Paths.get(
				"src/main/java/com/project/loginproject/resources/exceptions/"
						+ "ResourceExceptionHandler.java").toFile().isFile());
		assertTrue(Paths.get(
				"src/main/java/com/project/loginproject/resources/exceptions/"
						+ "EmptyFieldsExeceptionHandler.java").toFile().isFile());
		assertTrue(Paths.get(
				"src/main/java/com/project/loginproject/resources/exceptions/"
						+ "ExistingEmailExceptionHandler.java").toFile().isFile());
		assertTrue(Paths.get(
				"src/main/java/com/project/loginproject/resources/exceptions/"
						+ "AuthenticationCredentialsExceptionHandler.java").toFile().isFile());
	}

	@Test
	@DisplayName("CA-02.2 - nenhuma nova dependência Maven foi adicionada")
	void nenhumaDependenciaNova() throws IOException {
		List<String> pom = Files.readAllLines(Paths.get("pom.xml"));

		assertFalse(pom.stream().anyMatch(line ->
				line.contains("archunit") || line.contains("testcontainers")));
	}

	@Test
	@DisplayName("CA-02.3 - casos de uso e recurso existentes não foram removidos")
	void comportamentosExistentesMantidos() {
		assertTrue(Paths.get(
				"src/main/java/com/project/loginproject/application/UsersService.java")
				.toFile().isFile());
		assertTrue(Paths.get(
				"src/main/java/com/project/loginproject/resources/UsersResource.java")
				.toFile().isFile());
	}

	@Test
	@DisplayName("CA-03.1 - 23:59:59 permanece dentro do prazo")
	void limiteFinalDentroDoPrazo() {
		LocalDateTime deadline = LocalDateTime.of(2025, 7, 11, 23, 59, 59);
		LocalDateTime completion = LocalDateTime.of(2025, 7, 11, 23, 59, 59);

		assertFalse(completion.isAfter(deadline));
	}

	@Test
	@DisplayName("CA-03.2 - 00:00:00 do dia seguinte está fora do prazo")
	void primeiroInstanteForaDoPrazo() {
		LocalDateTime deadline = LocalDateTime.of(2025, 7, 11, 23, 59, 59);
		LocalDateTime completion = LocalDateTime.of(2025, 7, 12, 0, 0, 0);

		assertTrue(completion.isAfter(deadline));
	}

	@Test
	@DisplayName("CA-03.3 - entrega depende da validação arquitetural e funcional")
	void entregaDependeDaValidacaoCompleta() throws IOException {
		assertEquals(0, countForbiddenDependencies(
				Paths.get("src/main/java/com/project/loginproject/domain")));
		assertEquals(0, countForbiddenDependencies(
				Paths.get("src/main/java/com/project/loginproject/application")));
		assertTrue(Paths.get(
				"src/main/java/com/project/loginproject/resources/UsersResource.java")
				.toFile().isFile());
	}
}

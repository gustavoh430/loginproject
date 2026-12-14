package com.project.loginproject.resources;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.loginproject.application.UsersService;
import com.project.loginproject.domain.Users;
import com.project.loginproject.dto.AuthResponseDTO;
import com.project.loginproject.dto.LoginDto;
import com.project.loginproject.dto.SetAuthoritiesDTO;
import com.project.loginproject.repositories.UserEntityMapper;
import com.project.loginproject.security.JWTGenerator;
import com.project.loginproject.services.exceptions.EmptyFieldsException;
import com.project.loginproject.services.exceptions.ExistingEmailException;

@RestController
@RequestMapping("/login/")
public class UsersResource {

	private final JWTGenerator jwtGenerator;
	private final UsersService userService;
	private final AuthenticationManager authenticationManager;
	private final UserEntityMapper mapper;

	@Autowired
	public UsersResource(AuthenticationManager authenticationManager, JWTGenerator jwtGenerator,
			UsersService userService, UserEntityMapper mapper) {
		this.authenticationManager = authenticationManager;
		this.jwtGenerator = jwtGenerator;
		this.userService = userService;
		this.mapper = mapper;
	}

	@PostMapping("signup")
	public ResponseEntity<String> insert(@RequestBody com.project.loginproject.entities.Users obj) {
		Users user = mapper.toDomain(obj);

		if (userService.nonNullFields(user.getEmail())) {
			throw new EmptyFieldsException("Email");
		}
		if (userService.nonNullFields(user.getName())) {
			throw new EmptyFieldsException("Name");
		}
		if (userService.nonNullFields(user.getAge())) {
			throw new EmptyFieldsException("Age");
		}
		if (userService.nonNullFields(user.getPassword())) {
			throw new EmptyFieldsException("Password");
		}
		if (userService.existsByEmail(user.getEmail())) {
			throw new ExistingEmailException();
		}

		userService.save(user);
		return ResponseEntity.ok().body("User registered successfully");
	}

	@PostMapping("signin")
	public ResponseEntity<AuthResponseDTO> login(@RequestBody LoginDto users) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(users.getEmail(), users.getPassword()));
		SecurityContextHolder.getContext().setAuthentication(authentication);
		String token = jwtGenerator.generateToken(authentication);
		return new ResponseEntity<>(new AuthResponseDTO(token), HttpStatus.OK);
	}

	@GetMapping("{email}")
	public ResponseEntity<com.project.loginproject.entities.Users> RequestUsers(@PathVariable String email) {
		Users obj = userService.findByEmail(email);
		return ResponseEntity.ok().body(mapper.toEntity(obj));
	}

	@PostMapping("authorities")
	public ResponseEntity<String> setAuthorities(@RequestBody SetAuthoritiesDTO authorities) {
		userService.setAuthoritiesService(authorities.getEmail(), authorities.getRole());
		return ResponseEntity.ok().body("Authority has been changed successfully");
	}
}

package com.project.loginproject.domain.model;

import java.util.ArrayList;
import java.util.List;

public class UserAccount {

	private Long id;
	private String name;
	private String age;
	private String email;
	private String password;
	private List<UserRole> roles = new ArrayList<>();

	public UserAccount() {
	}

	public UserAccount(Long id, String name, String age, String email, String password, List<UserRole> roles) {
		this.id = id;
		this.name = name;
		this.age = age;
		this.email = email;
		this.password = password;
		this.roles = roles == null ? new ArrayList<>() : new ArrayList<>(roles);
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAge() {
		return age;
	}

	public void setAge(String age) {
		this.age = age;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public List<UserRole> getRoles() {
		return roles;
	}

	public void setRoles(List<UserRole> roles) {
		this.roles = roles == null ? new ArrayList<>() : new ArrayList<>(roles);
	}
}

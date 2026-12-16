package com.project.loginproject.domain.model;

import java.util.Objects;

public class UserRole {

	private Integer id;
	private String name;

	public UserRole() {
	}

	public UserRole(Integer id, String name) {
		this.id = id;
		this.name = name;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof UserRole)) {
			return false;
		}
		UserRole userRole = (UserRole) other;
		return Objects.equals(id, userRole.id) && Objects.equals(name, userRole.name);
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, name);
	}
}

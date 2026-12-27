package com.airport.security;

import com.airport.spec.Models;
import java.util.Objects;

@Models({"Person", "canRead"})
public abstract sealed class Person permits Passenger, Staff {
	private final String name;
	private final Level clearance;

	protected Person(String name, Level clearance) {
		this.name = Objects.requireNonNull(name);
		this.clearance = Objects.requireNonNull(clearance);
	}

	public String name() { return name; }
	public Level clearance() { return clearance; }

	public boolean canRead(Document document) {
		return document.visibility().atMost(clearance);
	}
}

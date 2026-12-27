package com.airport.security;

import com.airport.spec.Models;

@Models("Staff")
public final class Staff extends Person {
	public Staff(String name, Level clearance) {
		super(name, clearance);
	}
}

package com.airport.security;

import com.airport.spec.Models;

/** fact Clearances: a passenger always has PUBLIC clearance, so it cannot be chosen. */
@Models({"Passenger", "Clearances"})
public final class Passenger extends Person {
	public Passenger(String name) {
		super(name, Level.PUBLIC);
	}
}

package com.airport.flight;

import com.airport.security.Person;
import com.airport.spec.Models;

/** validUntil == null means that no expiry is modelled. */
@Models("Passport")
public record Passport(Person bearer, Integer validUntil) {
	public boolean validAt(int slot) {
		return validUntil == null || slot <= validUntil;
	}
}

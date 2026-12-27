package com.airport.security;

import com.airport.spec.Contract;
import com.airport.spec.Models;

/** A one-way door with a lock. */
@Models({"Door", "Layout"})
public record Door(Area from, Area to) {
	public Door {
		Contract.require(from.terminal().equals(to.terminal()) || to.level() != Level.PUBLIC,
				"Layout: a door between terminals is locked");
	}

	/** fact Layout: the lock always matches the area behind it, so it is derived. */
	public Level needs() {
		return to.level();
	}

	public boolean opensFor(Person person) {
		return needs().atMost(person.clearance());
	}
}

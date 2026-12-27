package com.airport.flight;

import com.airport.security.Zone;
import com.airport.spec.Contract;
import com.airport.spec.Models;

/** The departure slot is an int; its order replaces util/ordering[Slot]. */
@Models({"Flight", "Slot", "FlightConsistency"})
public record Flight(String number, Airplane plane, Stand stand, int dep, Zone dest) {
	public Flight {
		Contract.require(stand.terminal().zone() == dest, "FlightConsistency: stand matches destination zone");
	}

	/** fact FlightConsistency: airline = plane.owner, so it is derived. */
	public Airline airline() {
		return plane.owner();
	}
}

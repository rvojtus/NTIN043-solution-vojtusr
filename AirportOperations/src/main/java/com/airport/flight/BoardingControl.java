package com.airport.flight;

import com.airport.security.Passenger;
import com.airport.security.Person;
import com.airport.security.Zone;
import com.airport.spec.Contract;
import com.airport.spec.Models;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class BoardingControl {
	private final Set<Ticket> tickets = new HashSet<>();
	private final Map<Person, Passport> passports = new HashMap<>();

	/**
	 * The capacity check is NOT a fact of the model: there it is only the
	 * assertion NoOverbooking, which is expected to fail.
	 */
	@Models({"Tickets", "overbooked"})
	public void sell(Ticket ticket) {
		Contract.require(!tickets.contains(ticket), "Tickets: one ticket per passenger and flight");
		var sold = tickets.stream().filter(t -> t.flight().equals(ticket.flight())).count();
		Contract.require(sold < ticket.flight().plane().capacity(), "NoOverbooking: flight is full");
		tickets.add(ticket);
	}

	@Models("Passports")
	public void register(Passport passport) {
		Contract.require(!passports.containsKey(passport.bearer()), "Passports: at most one per person");
		passports.put(passport.bearer(), passport);
	}

	@Models({"mayBoard", "validPassport"})
	public boolean mayBoard(Passenger passenger, Flight flight) {
		if (!tickets.contains(new Ticket(passenger, flight))) {
			return false;
		}
		if (flight.dest() != Zone.NON_SCHENGEN) {
			return true;
		}
		var passport = passports.get(passenger);
		return passport != null && passport.validAt(flight.dep());
	}
}

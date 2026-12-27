package com.airport;

import static org.junit.jupiter.api.Assertions.*;

import com.airport.flight.*;
import com.airport.security.*;
import org.junit.jupiter.api.Test;

class BoardingTest {
	private final Stand stand = new Stand("B1", new Terminal("T2", Zone.NON_SCHENGEN));
	private final Airplane plane = new Airplane("OK-ABC", new Airline("OK"), 1);
	private final Flight flight = new Flight("OK1", plane, stand, 5, Zone.NON_SCHENGEN);
	private final Passenger ann = new Passenger("Ann");
	private final BoardingControl control = new BoardingControl();

	@Test // assert BoardingNeedsTicket
	void boardingNeedsTicket() {
		control.register(new Passport(ann, null));
		assertFalse(control.mayBoard(ann, flight));
	}

	@Test // pred validPassport, including the boundary slot
	void nonSchengenNeedsValidPassport() {
		control.sell(new Ticket(ann, flight));
		assertFalse(control.mayBoard(ann, flight));
		control.register(new Passport(ann, 5));
		assertTrue(control.mayBoard(ann, flight));
	}

	@Test
	void expiredPassportIsRefused() {
		control.sell(new Ticket(ann, flight));
		control.register(new Passport(ann, 4));
		assertFalse(control.mayBoard(ann, flight));
	}

	@Test // assert NoOverbooking
	void flightCannotBeOverbooked() {
		control.sell(new Ticket(ann, flight));
		assertThrows(IllegalStateException.class, () -> control.sell(new Ticket(new Passenger("Joe"), flight)));
	}

	@Test // fact FlightConsistency
	void standCannotBeDoubleBooked() {
		var schedule = new Schedule();
		schedule.add(flight);
		var other = new Airplane("OK-DEF", new Airline("OK"), 1);
		assertThrows(IllegalStateException.class,
				() -> schedule.add(new Flight("OK2", other, stand, 5, Zone.NON_SCHENGEN)));
	}
}

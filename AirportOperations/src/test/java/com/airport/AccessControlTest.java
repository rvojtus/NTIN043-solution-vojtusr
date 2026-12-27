package com.airport;

import static org.junit.jupiter.api.Assertions.*;

import com.airport.security.*;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AccessControlTest {
	private final Terminal t1 = new Terminal("T1", Zone.SCHENGEN);
	private final Area hall = new Area("hall", t1, Level.PUBLIC);
	private final Area baggage = new Area("baggage", t1, Level.CONFIDENTIAL);
	private final Area server = new Area("server", t1, Level.SECRET);
	private final AirportLayout layout = new AirportLayout(Set.of(hall), Set.of(hall, baggage, server),
			List.of(new Door(hall, baggage), new Door(baggage, server)));

	@Test // assert PassengersStayOutOfRestricted
	void passengersStayOutOfRestrictedAreas() {
		assertEquals(Set.of(hall), layout.reachable(new Passenger("Ann")));
	}

	@Test // run showStaffInRestricted
	void staffReachAreasUpToTheirClearance() {
		assertEquals(Set.of(hall, baggage), layout.reachable(new Staff("Bob", Level.CONFIDENTIAL)));
		assertTrue(layout.reachable(new Staff("Eve", Level.SECRET)).contains(server));
	}

	@Test // assert NoSecretReadByPublic
	void publicCannotReadSecretDocuments() {
		assertFalse(new Passenger("Ann").canRead(new Document("plan", Level.SECRET)));
	}

	@Test // fact Layout
	void unconnectedAreaIsRejected() {
		assertThrows(IllegalStateException.class,
				() -> new AirportLayout(Set.of(hall), Set.of(hall, server), List.of()));
	}

	@Test // assert PassengersCanReachEveryTerminal
	void passengersReachEveryTerminal() {
		var other = new Area("hall 2", new Terminal("T2", Zone.NON_SCHENGEN), Level.PUBLIC);
		var both = new AirportLayout(Set.of(hall, other), Set.of(hall, other), List.of());
		assertEquals(Set.of(hall, other), both.reachable(new Passenger("Ann")));
	}

	@Test // fact Layout
	void terminalWithoutEntranceIsRejected() {
		var other = new Area("hall 2", new Terminal("T2", Zone.NON_SCHENGEN), Level.PUBLIC);
		assertThrows(IllegalStateException.class,
				() -> new AirportLayout(Set.of(hall), Set.of(hall, other), List.of()));
	}
}

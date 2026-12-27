package com.airport.flight;

import com.airport.spec.Contract;
import com.airport.spec.Models;
import java.util.ArrayList;
import java.util.List;

public final class Schedule {
	private final List<Flight> flights = new ArrayList<>();

	@Models("FlightConsistency")
	public void add(Flight flight) {
		for (var other : flights) {
			if (other.dep() == flight.dep()) {
				Contract.require(!other.plane().equals(flight.plane()), "FlightConsistency: plane double booked");
				Contract.require(!other.stand().equals(flight.stand()), "FlightConsistency: stand double booked");
			}
		}
		flights.add(flight);
	}

	public List<Flight> flights() {
		return List.copyOf(flights);
	}
}

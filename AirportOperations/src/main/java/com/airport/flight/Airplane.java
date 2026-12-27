package com.airport.flight;

import com.airport.spec.Contract;
import com.airport.spec.Models;

@Models({"Airplane", "Planes"})
public record Airplane(String registration, Airline owner, int capacity) {
	public Airplane {
		Contract.require(capacity > 0, "Planes: capacity is positive");
	}
}

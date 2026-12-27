package com.airport.flight;

import com.airport.security.Passenger;
import com.airport.spec.Models;

@Models("Ticket")
public record Ticket(Passenger holder, Flight flight) {}

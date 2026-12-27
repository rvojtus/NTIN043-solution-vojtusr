package com.airport.flight;

import com.airport.security.Terminal;
import com.airport.spec.Models;

@Models("Stand")
public record Stand(String name, Terminal terminal) {}

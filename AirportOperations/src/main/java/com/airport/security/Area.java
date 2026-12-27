package com.airport.security;

import com.airport.spec.Models;

@Models("Area")
public record Area(String name, Terminal terminal, Level level) {}

package com.airport.security;

import com.airport.spec.Models;

@Models("Terminal")
public record Terminal(String name, Zone zone) {}

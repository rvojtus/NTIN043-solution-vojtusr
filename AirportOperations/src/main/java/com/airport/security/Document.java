package com.airport.security;

import com.airport.spec.Models;

@Models("Document")
public record Document(String title, Level visibility) {}

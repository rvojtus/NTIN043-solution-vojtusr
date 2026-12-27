package com.airport.security;

import com.airport.spec.Models;

/** Declaration order is the ordering of fact LevelOrder. */
@Models({"Level", "Public", "Confidential", "Secret", "LevelOrder"})
public enum Level {
	PUBLIC, CONFIDENTIAL, SECRET;

	public boolean atMost(Level other) {
		return compareTo(other) <= 0;
	}
}

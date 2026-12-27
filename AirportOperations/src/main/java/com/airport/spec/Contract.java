package com.airport.spec;

/** Runtime check of a model constraint, reported under its name in airport.als. */
public final class Contract {
	private Contract() {}

	public static void require(boolean condition, String constraint) {
		if (!condition) {
			throw new IllegalStateException("Violated: " + constraint);
		}
	}
}

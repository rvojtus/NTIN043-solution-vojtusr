package com.airport.security;

import com.airport.spec.Contract;
import com.airport.spec.Models;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Models({"Entrance", "Layout"})
public final class AirportLayout {
	private final Set<Area> entrances;
	private final List<Door> doors;

	public AirportLayout(Set<Area> entrances, Set<Area> areas, List<Door> doors) {
		Contract.require(entrances.stream().allMatch(e -> e.level() == Level.PUBLIC), "Layout: entrances are public");
		for (var area : areas) {
			var own = entrances.stream().filter(e -> e.terminal().equals(area.terminal())).count();
			Contract.require(own == 1, "Layout: each terminal has exactly one entrance");
		}
		this.entrances = Set.copyOf(entrances);
		this.doors = List.copyOf(doors);
		Contract.require(search(null).containsAll(areas), "Layout: every area is connected to an entrance");
	}

	@Models({"step", "reachable"})
	public Set<Area> reachable(Person person) {
		return search(person);
	}

	/** Breadth-first search from all entrances; a null person ignores the locks. */
	private Set<Area> search(Person person) {
		var seen = new HashSet<Area>(entrances);
		var queue = new ArrayDeque<Area>(seen);
		while (!queue.isEmpty()) {
			var area = queue.remove();
			for (var door : doors) {
				if (door.from().equals(area) && (person == null || door.opensFor(person)) && seen.add(door.to())) {
					queue.add(door.to());
				}
			}
		}
		return seen;
	}
}

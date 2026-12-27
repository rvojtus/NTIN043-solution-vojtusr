module airport

/* ============================================================
 * Airport operations - Alloy (NTIN043)
 * ============================================================ */

open util/ordering[Level] as lvl
open util/ordering[Slot] as time

/* ---------- Airplanes (capacity) ---------- */
sig Airplane {
	owner: one Airline,
	capacity: one Int
}

/* ---------- Stands ---------- */
sig Stand { 
	terminal: one Terminal 
}

/* ---------- Flights (with schedule) ---------- */
sig Slot {} // discrete, ordered time slots

sig Flight {
	airline: one Airline,
	plane: one Airplane,
	stand: one Stand,
	dep: one Slot, // scheduled departure
	dest: one Zone // Schengen / NonSchengen destination
}

/* ---------- Airlines ---------- */
sig Airline {}

/* ---------- Persons (passengers and staff) ---------- */
abstract sig Person {
	clearance: one Level
}
sig Passenger extends Person {}
sig Staff extends Person {}

/* ---------- Tickets ---------- */
sig Ticket {
	holder: one Passenger,
	flight: one Flight
}

/* ---------- Security control (passports) ---------- */
sig Passport {
	bearer: one Person,
	valid: lone Slot // expiry; none = no expiry modelled
}

/* ---------- Terminal buildings (Schengen X rest of the world) ---------- */
abstract sig Zone {}
one sig Schengen, NonSchengen extends Zone {}

sig Terminal {
	zone: one Zone
}

/* ---------- Restricted areas with limited access ---------- */
abstract sig Level {}
one sig Public, Confidential, Secret extends Level {}

sig Area {
	terminal: one Terminal,
	level: one Level // Public = open, higher = restricted
}
sig Entrance extends Area {} // landside entry point, one per terminal

/* ---------- Doors / locks ---------- */
sig Door {
	from, to: one Area,
	needs: one Level // lock: minimum clearance to pass
}

/* ---------- Documents with visibility levels ---------- */
sig Document {
	visibility: one Level
}

/* ============================================================
 * Facts
 * ============================================================ */
// Security levels are ordered: Public < Confidential < Secret.
fact LevelOrder {
	lvl/first = Public
	lvl/next[Public] = Confidential
	lvl/next[Confidential] = Secret
}

// Every airplane has room for at least one passenger.
fact Planes {
	all a: Airplane | a.capacity > 0
}

// Flights use their own airline's plane, a stand in the right zone, and share nothing in a slot.
fact FlightConsistency {
	all f: Flight | f.airline = f.plane.owner
	all f: Flight | f.stand.terminal.zone = f.dest // terminal matches Schengen/non-Schengen
	// no double booking of plane / stand in the same slot
	all disj f, g: Flight | f.dep = g.dep implies (f.plane != g.plane and f.stand != g.stand)
}

// A passenger has at most one ticket per flight.
fact Tickets {
	all disj t, u: Ticket | not (t.holder = u.holder and t.flight = u.flight)
}

// A person has at most one passport.
fact Passports {
	all p: Person | lone bearer.p
}

// How terminals, areas and doors may be arranged and locked.
fact Layout {
	Entrance.level = Public // anyone can enter
	all t: Terminal | one e: Entrance | e.terminal = t // one way in per terminal
	all d: Door | d.needs = d.to.level // lock matches area behind it
	all d: Door | d.from.terminal = d.to.terminal or d.needs != Public // doors between terminals are locked
	Area in Entrance.*(~from.to) // every area connected to an entrance
}

// Passengers never have more than public clearance.
fact Clearances {
	all p: Passenger | p.clearance = Public
}

/* ============================================================
 * Predicates
 * ============================================================ */
// One step a person can take through doors they are cleared for.
fun step[p: Person]: Area -> Area {
	{ a, b: Area | some d: Door | d.from = a and d.to = b and lvl/lte[d.needs, p.clearance] }
}

// Areas a person can reach, starting from any entrance.
fun reachable[p: Person]: set Area { Entrance.*(step[p]) }

// A person may read documents up to their own clearance.
pred canRead[p: Person, d: Document] { lvl/lte[d.visibility, p.clearance] }

// The person has a passport that has not expired at the given time.
pred validPassport[p: Person, at: Slot] {
	some pp: Passport | pp.bearer = p and (no pp.valid or time/lte[at, pp.valid])
}

// Boarding needs a ticket, plus a valid passport when leaving Schengen.
pred mayBoard[p: Passenger, f: Flight] {
	some t: Ticket | t.holder = p and t.flight = f
	f.dest = NonSchengen implies validPassport[p, f.dep]
}

// More tickets were sold for the flight than the plane has seats.
pred overbooked[f: Flight] { #{t: Ticket | t.flight = f} > f.plane.capacity }

/* ============================================================
 * Assertions and scenarios
 * ============================================================ */
// No flight has more tickets than seats. Expected to FAIL: no capacity fact (under-constraining).
assert NoOverbooking {
	all f: Flight | not overbooked[f]
}
check NoOverbooking for 5 but 5 Int

// Passengers can only get to public areas.
assert PassengersStayOutOfRestricted {
	all p: Passenger | no (reachable[p] & { a: Area | a.level != Public })
}
check PassengersStayOutOfRestricted for 6

// Passengers can get into every terminal.
assert PassengersCanReachEveryTerminal {
	all p: Passenger, t: Terminal | some a: reachable[p] | a.terminal = t
}
check PassengersCanReachEveryTerminal for 6

// A person with public clearance cannot read secret documents.
assert NoSecretReadByPublic {
	all p: Person, d: Document |
		(p.clearance = Public and d.visibility = Secret) implies not canRead[p, d]
}
check NoSecretReadByPublic for 5

// Nobody may board a flight without a ticket for it.
assert BoardingNeedsTicket {
	all p: Passenger, f: Flight | mayBoard[p, f] implies some t: Ticket | t.holder = p and t.flight = f
}
check BoardingNeedsTicket for 5

// Sanity scenarios (non-vacuity)

// Some passenger can board a flight leaving Schengen.
run showNonSchengenBoarding {
	some p: Passenger, f: Flight | f.dest = NonSchengen and mayBoard[p, f]
} for 5 but 5 Int

// Some staff member can get into a secret area.
run showStaffInRestricted {
	some s: Staff | some (reachable[s] & { a: Area | a.level = Secret })
} for 6

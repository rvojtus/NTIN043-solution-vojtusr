# Airport Operations

### Solution documentation (Task 2)

## 1. Overview

Domain: airport operations - airport serving the capital city of a middle-sized country (like Prague or Vienna).

The model is written in Alloy, in the single file `airport.als`. It has four parts: signatures (in the order of the assignment), facts, functions and predicates, and assertions with `check` and `run` commands.

| Concept from the assignment | In the model |
|---|---|
| airplanes (capacity) | `Airplane` |
| stands | `Stand` |
| flights with schedule | `Flight`, `Slot` |
| airlines | `Airline` |
| passengers | `Person`, `Passenger`, `Staff` |
| tickets | `Ticket` |
| security control (passports) | `Passport`, `validPassport`, `mayBoard` |
| terminal buildings | `Terminal`, `Zone` |
| restricted areas | `Area`, `Entrance`, `Level` |
| doors and locks | `Door`, `step`, `reachable` |
| documents with visibility levels | `Document`, `canRead` |

## 2. Key design decisions

**One ordered scale of levels.** `Level` (`Public`, `Confidential`, `Secret`) is used for document visibility, area sensitivity, door locks and personal clearance. All access rules are then the same comparison, "required level at most clearance". The price is that the model cannot express permissions that are not ordered, for example staff allowed in the baggage hall but not in the control tower of the same level.

**The airport is a directed graph.** Areas are nodes and doors are edges. Access control is a question of which areas are reachable using only the doors a person may open. Doors are one-way, so a two-way passage needs two doors.

**A lock matches the area behind it.** A fact requires `d.needs = d.to.level`, so a restricted area cannot have a forgotten weak door. The model therefore assumes correct lock configuration and cannot be used to find misconfigured locks.

**Separate terminals.** Each terminal has a zone (Schengen or non-Schengen) and exactly one public entrance. Doors between terminals are always locked for the public. A flight's stand must be in a terminal of the same zone as its destination.

**Time is a sequence of abstract slots.** A flight departs in one `Slot`, and no plane or stand serves two flights in the same slot. There are no durations, delays or arrivals.

**Static model.** An instance is a snapshot of the airport. It says where a person could get, not where they are or how they moved.

**Facts versus predicates.** Rules that must always hold are facts (for example no double booking of a stand). Conditions that may be true or false in a valid airport are predicates (`mayBoard`, `overbooked`).

**Capacity is deliberately not a fact.** `NoOverbooking` is only asserted, so the Analyzer can show a counterexample with more tickets than seats. This demonstrates how an under-constrained model is detected.

## 3. More advanced usage of Alloy

**Ordering module.** `util/ordering` is opened twice, with aliases:

```alloy
open util/ordering[Level] as lvl
open util/ordering[Slot] as time
```

It provides `first`, `next` and `lte`. The fact `LevelOrder` fixes which atom comes first, because the module by itself chooses an arbitrary order. A side effect is that an ordered signature always has exactly as many atoms as the scope allows.

**Subtyping.** `abstract sig` with `extends` splits `Person` into passengers and staff, and `Zone` and `Level` into fixed values declared with `one sig`.

**Relational join.** Navigation is written as a join, also backwards: `bearer.p` is the set of passports of person `p`, and `f.stand.terminal.zone` goes over three relations.

**Set comprehension.** `step[p]` builds a new binary relation, the graph of doors that person `p` can open:

```alloy
{ a, b: Area | some d: Door | d.from = a and d.to = b and lvl/lte[d.needs, p.clearance] }
```

**Transitive closure.** `Entrance.*(step[p])` is every area reachable in zero or more steps. Reachability cannot be expressed in plain first-order logic, so this is where Alloy is clearly stronger. The same operator, `Entrance.*(~from.to)`, requires that no area is disconnected.

**Integers.** `capacity` is an `Int` and `overbooked` uses the cardinality operator `#`. Integers are bounded, so the commands set the bit width (`5 Int` means -16 to 15). A too small width causes overflow.

## 4. Verification commands

All commands search only within the given scope. A `check` without a counterexample is not a proof.

| Command | Question | Result |
|---|---|---|
| `check NoOverbooking` | Can a flight have more tickets than seats? | counterexample |
| `check PassengersStayOutOfRestricted` | Can a passenger reach a restricted area? | no counterexample |
| `check PassengersCanReachEveryTerminal` | Is every terminal open to passengers? | no counterexample |
| `check NoSecretReadByPublic` | Can a public person read a secret document? | no counterexample |
| `check BoardingNeedsTicket` | Can anyone board without a ticket? | no counterexample |
| `run showNonSchengenBoarding` | Is boarding outside Schengen possible at all? | instance |
| `run showStaffInRestricted` | Can some staff reach a secret area? | instance |

The results were obtained with Alloy 6.2.0, with the scopes given in `airport.als`. They were the same when solutions with integer overflow were excluded.

The `run` commands guard against contradictory facts, which would make every `check` succeed. Several assertions follow almost directly from the facts and definitions (for example `BoardingNeedsTicket`), so they protect against later changes more than they discover new properties.

## 5. Use of AI

I used Claude Sonnet 5.6 (Anthropic) through Claude Code. It assisted with the Alloy model (`airport.als`), generated the Java prototype and its tests, and assisted with text of the documentation and evaluation (Tasks 2–4). It also ran the model's commands in Alloy 6.2.0. I directed the work and reviewed the results.

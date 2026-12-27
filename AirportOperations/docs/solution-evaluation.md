# Evaluation of the solution (Task 3)

## 1. Level of abstraction

The model is very abstract. It describes which configurations of the airport are allowed, not how the airport operates.

| Area | What is ignored |
|---|---|
| Time | durations, delays, boarding times, dates; a flight has only a departure slot |
| Flights | arrivals, origin, cancellations, transfers; the destination is only a zone |
| Aircraft | type and size, seats, baggage, whether the plane fits the stand |
| Ground side | gates, check-in, runways; stands are not connected to areas |
| People | identity data, staff roles, visitors, position and movement |
| Security | screening, boarding passes, authentication, alarms, logging |
| Documents | content, owner, need-to-know, writing and sharing |
| Doors | open or closed state, emergency exits |

Most of these do not affect the properties that are checked. Two do: without positions the model cannot say that a passenger did pass a control, and without a link between stands and areas it cannot say that a boarding passenger can get to the plane.

## 2. Level of approximation

### 2.1 Over-specification (too restrictive)

Valid real situations that the model forbids:

- A flight's airline always owns the plane. This excludes leasing and code sharing.
- A person has at most one passport. This excludes dual citizenship.
- Each terminal has exactly one entrance.
- A lock always equals the level of the area behind it, so a door cannot be stricter, for example a locked exit into a public hall.
- A door between terminals must be locked, and its lock equals the target's level. So no door can lead into the public area of another terminal, not even for staff.
- All passengers have `Public` clearance, so there is no area that is open only to passengers with a boarding pass (airside).

### 2.2 Under-specification (too permissive)

Unrealistic situations that the model allows:

- A flight can have more tickets than the plane has seats.
- A passenger can hold tickets for two flights in the same slot.
- A passport without an expiry slot is valid forever.
- A door can lead from an area to itself, and an area can have a way in but no way out.
- Any staff member can have any clearance, including `Public`, with no relation to their job.
- `mayBoard` checks only the ticket and the passport, not security screening or location.

## 3. Ambiguity versus precision

The model is precise in the sense that every construct has a defined meaning and the Analyzer decides whether an instance satisfies it. For example, it is unambiguous that a passport is still valid in its expiry slot (`time/lte`), a detail that a text description usually leaves open.

Ambiguity remains in how the model relates to reality:

- `Level` means sensitivity on areas and documents, but permission on people. The names do not say that one scale is meant to serve both.
- `Slot` is used both for departure times and passport expiry, although the two have very different granularity.
- `reachable` means "could get there", not "is or was there".
- A missing `valid` can be read as "never expires" or as "unknown". The model chooses the first.
- `dest` is a zone, so arriving flights cannot be expressed, and it is easy to assume they can.

Precision is also limited by the scope: a `check` says nothing about instances larger than the given bounds.

## 4. Completeness

The model covers every entity listed in the assignment, but not all scenarios. It is static, so no scenario that is a sequence of events can be expressed.

The commands of the model were run with Alloy 6.2.0 and gave the expected results.

| Scenario | Coverage |
|---|---|
| Scheduling flights without double booking of planes and stands | covered |
| Matching stands to Schengen and non-Schengen flights | covered |
| Access to restricted areas by clearance | covered |
| Reading documents by visibility level | covered |
| Boarding with ticket and passport | partly, without screening or location |
| Selling tickets within capacity | only detected (`NoOverbooking`), not enforced |
| Input validation | hardly covered |
| Movement of passengers, transfers | not covered |
| Arrivals and border control | not covered |
| Changes: delays, cancellations, stand reassignment, revoking access | not covered |


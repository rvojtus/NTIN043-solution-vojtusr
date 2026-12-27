# Prototype implementation (Task 4)

## Scope

The prototype is a Java 21 Maven project covering access control (areas, doors, clearance, documents) and boarding (flights, tickets, passports, capacity). It was generated with Claude (Anthropic) using `airport.als` as input. Run the tests with `mvn test`.

## Mapping from the model to the code

| Alloy | Java |
|---|---|
| `sig` | class, record or enum |
| `abstract sig` with `extends` | sealed class (`Person`), enum (`Zone`, `Level`) |
| `fact` on one object | constructor check (`Airplane`, `Flight`, `Door`) |
| `fact` on many objects | check in the class that owns the collection (`Schedule`, `BoardingControl`, `AirportLayout`) |
| `fact` defining a value | derived method (`Flight.airline()`, `Door.needs()`) |
| `pred`, `fun` | method (`mayBoard`, `reachable`) |
| `util/ordering` | enum order (`Level`), `int` (`Slot`) |
| `assert`, `run` | unit test |

Every implementing class or method is annotated with `@Models`, which names the model elements it covers.

## Where code and model differ

- **Capacity is enforced only in the code.** `BoardingControl.sell` refuses an overbooked flight, but the model has no such fact, so `check NoOverbooking` is expected to find a counterexample. The model should get the fact.
- **Identity.** Alloy atoms are always distinct. Java records compare by value, so two passengers are distinct objects, but two airlines with the same code are equal.
- **Invariants hold only where they are checked.** The prototype keeps objects immutable and collections private to limit the ways around the checks.

## A problem in the model found while implementing

The model first had a single `Entrance`, while `fact Layout` requires a door between terminals to have a lock above `Public`. Passengers have `Public` clearance, so they could never leave the entrance's terminal: the model was over-constrained. No assertion detected it, because `showNonSchengenBoarding` does not require the passenger to reach the stand.

The fix gives every terminal its own entrance and keeps the doors between terminals locked. The new assertion `PassengersCanReachEveryTerminal` covers the property. It does not model transfer passengers moving between terminals.

## Validating the implementation against the model

1. **Traceability test (no missing features).** `TraceabilityTest` compares the names in `airport.als` with the `@Models` annotations. It fails if a `sig`, `fact`, `pred` or `fun` has no matching code, or the code refers to one that no longer exists.
2. **Unit tests from assertions and scenarios (consistency).** Tests are derived from the `assert` and `run` commands of the model and check that the code behaves the same way in those scenarios.
3. **Runtime contracts.** The code checks the facts when objects are created or changed, and reports a violation under the name of the fact.

Running the tests on every commit would catch most differences early. The limits are that the traceability test compares names only, and the tests and contracts cover only the executed cases, so a change in the meaning of a fact still needs a manual review.

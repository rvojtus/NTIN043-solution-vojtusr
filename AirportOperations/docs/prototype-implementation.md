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

| Method | Finds | Limits | Status |
|---|---|---|---|
| Traceability test: compare the names in `airport.als` with `@Models` | missing features, references to removed elements | checks names only, not behaviour | implemented (`TraceabilityTest`) |
| Unit tests derived from `assert` and `run` | wrong behaviour in the chosen scenarios | only the chosen scenarios | implemented |
| Tests generated from Alloy instances and counterexamples (through the Alloy Java API) | disagreements within the model's scope | needs a mapping from atoms to objects | proposed |
| Property-based testing (e.g. jqwik): random operations, then check all facts | invariants broken by unusual call sequences | random, not exhaustive | proposed |
| Runtime contracts | violations during execution | only on executed paths | implemented (`Contract`) |
| Static verification (JML with OpenJML) | violations on any input | high annotation effort | proposed |
| Review of model and code side by side, by a person or an AI tool | differences in meaning | not repeatable, can be wrong | proposed |

A practical setup is to run the traceability test and the tests on every commit, so that a change to the model that is not reflected in the code fails the build. The traceability test works in one direction per name: it cannot tell that a fact changed its content but kept its name, so such changes still need review.

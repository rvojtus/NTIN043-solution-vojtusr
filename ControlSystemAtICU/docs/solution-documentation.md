# Control System at ICU

### Solution documentation (Task 2)

## 1. Overview

Algebraic specification of a control system for an Intensive Care Unit (ICU), written in Maude ([ICU.maude](../ICU.maude)). It monitors a patient, reacts to dangerous values, and models a basic robot-assisted surgery.

| Module | Purpose | Response |
|---|---|---|
| `PATIENT` | shared base: the state is a set of components | |
| `PRESSURE-MONITOR` | systolic blood pressure | nurse alert above 140, dropper below 90 |
| `OXYGEN-MONITOR` | oxygen saturation | ventilator below 90 % |
| `PAIN-MONITOR` | pain scale 0-10 | nurse alert from 7 |
| `HEART-MONITOR` | heart rate | nurse alert below 50 or above 120 |
| `TEMPERATURE-MONITOR` | body temperature | nurse alert below 35 or above 38 |
| `PATIENT-MONITOR` | all five monitors together | |
| `OPERATING-TABLE` | surgery phases, robot, surgeon console | robot stops if the console disconnects |

## 2. Key design decisions

- **Reactions are equations, changes are rules.** Equations are applied before the next rule, so reactions are immediate. Patient changes, treatments and surgery steps are rules.
- **One module per monitor.** Monitors share no data, so each is checked on its own. This avoids state explosion (99,792 states combined).
- **Separate alerts.** The nurse knows why they were called. An alert stays on until the nurse attends.
- **Sensor faults.** An implausible reading, such as a negative pressure, becomes a fault component that drives no device. The plausible ranges are placeholders.
- **Finite values.** Vital signs move in fixed steps within bounds, so model checking terminates.

## 3. More advanced usage of Maude

- **Associative and commutative operator with identity** (`__`): components can be matched in any order.
- **Conditional equations and rules** (`ceq`, `crl`) for thresholds.
- **`owise`** to make propositions false by default.
- **LTL model checker** for safety properties, and **`search`** for reachability.

## 4. Verification commands

Run from the `ControlSystemAtICU` folder, with `MAUDE_LIB` pointing to the Maude installation:

```bash
maude ICU.maude
```

Loading the file runs these checks:

| Property or scenario | Result |
|---|---|
| Each dangerous vital sign immediately has its alert or device on (6 checks) | `true` |
| Robot never moves without anaesthesia | `true` |
| Robot never moves without a connected console | `true` |
| Surgery never starts with an empty table | `true` |
| Normal surgery reaches `done` | solution found |


```bash
maude tests.maude
```

Additional commands:

```maude
*** the dangerous condition can occur, so expect a counterexample
red in PRESSURE-CHECK : modelCheck(pressureInit, [] ~ isHighBP) .

*** the combined monitors have no deadlock, so expect no solution
search in PATIENT-MONITOR : init =>! S:Icu .

*** a lost connection stops the robot, so expect a solution
search [1] in OPERATING-CHECK : surgeryInit =>* phase(operating) robot(stopped) R:Icu .
```

## 5. Use of AI

Claude Sonnet (Anthropic) was used to explain Maude, restructure parts of the specification (a split into multiple modules), syntax checking, run the checks and draft this document.

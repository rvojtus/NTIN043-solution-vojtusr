# Evaluation of the solution (Task 4)

## 1. Level of abstraction

The model ignores:

- time: there are no durations, delays or deadlines
- physiology: vital signs change independently, in fixed steps
- devices: no dose, flow rate, alarm sound or hardware failure
- surgery: no instruments or individual surgeon commands
- people and data: one patient, one unnamed nurse, no reports or records
- authorization: no surgery authorization, no doctor specialization check

## 2. Level of approximation

### 2.1 Over-specification (too restrictive)

- Treatment by the nurse always succeeds at once and restores one fixed value.
- Pressure only rises while the dropper is on, and oxygen only rises while the ventilator is on.
- Surgery follows one fixed order and cannot be aborted.

### 2.2 Under-specification (too permissive)

- Nothing forces the nurse to come or a device to act
- The console connection may drop forever, so surgery may never finish.
- Surgery ignores the vital signs: no designated responses are modeled, surgery continues
- A sensor fault discards a pending alert, so an unacknowledged alarm can disappear.

## 3. Ambiguity versus precision

Thresholds, reactions and their priority over other changes are precisely defined. For example, pressure of exactly 140 raises no alert. The limits themselves are placeholders, not clinical values. "Some fluid" and "more oxygen" remain abstract: only on/off and a fixed step are modeled.

## 4. Completeness

**Covered:** pressure, oxygen, pain, heart rate, temperature, simultaneous alerts, implausible sensor readings, normal surgery, empty operating table and lost console connection.

**Missing:**

- reports produced by the system
- repair of a faulty sensor, and readings that are plausible but wrong
- sensor, dropper, ventilator or anaesthesia failures

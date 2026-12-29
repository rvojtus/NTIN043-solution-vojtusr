# Prototype implementation (Task 5)

## Scope

A console prototype in Java and Maven ([prototype](../prototype)), generated with Claude Code. Sensor readings and commands are typed or piped in, and it prints the required actions. Maude runs as a separate process and makes every control decision. There is no real hardware, GUI or persistence.

Run from the `prototype` folder. It needs Java 21 or newer and Maude; set `MAUDE_HOME`.

```bash
mvn package
```

```bash
java -cp target/classes icu.Main < scenario.txt
```

## Mapping from the model to the code

| Model | Code |
|---|---|
| monitor component, e.g. `pressure(BP, A, D)` | a term held per `Vital` |
| equations (reactions, sensor faults) | `red` on each new reading |
| nurse rules | `srew ... using <rule>` on `ack` |
| surgery rules | `srew ... using <rule>` on `surgery <step>`; not applicable means refused |
| `...Init` constants | the starting state |

The Java code has no thresholds and no control rules. It depends on the model's module, operator and rule names, and on the order of arguments (value first).

## Where code and model differ

- **Patient changes and device effects are not used.** Rules such as `bp-falls` or `dropper-delivers-fluid` describe the environment; in the prototype, sensors provide the values.
- **Acknowledging keeps the measured value.** The model's nurse rules also reset the value, but software cannot change a patient. Only the alert status is taken, so the alert returns at once if the value is still abnormal.
- **One operating room and one patient**, without the `patient` component.

## A problem in the model found while implementing

A sensor fault replaces the whole component, so a pending alert and the device status are **lost**. After the next valid reading the monitor starts from its initial status. For example, an unacknowledged high-pressure alert disappears if the sensor then sends an implausible value.

**Possible resolution (not applied):** keep the alert status inside the fault component, such as `pressureFault(A)`.

## Mistakes made by the AI

- The first build configuration used a JUnit version that was not fully available offline.
- Earlier, while editing the model, a missing variable declaration made Maude skip equations, and the checks passed without testing anything.

## Validating the implementation against the model

- At start, the prototype loads `ICU.maude` and refuses to run if it reports a warning, a `false` check or a counterexample.
- Six JUnit tests run against the real model: normal readings, the dropper's hysteresis, latched and returning alerts, a sensor fault and surgery with a lost connection. All pass.
- [scenario.txt](../prototype/scenario.txt) is an end-to-end demonstration.

## Conclusion

Because the model is executed directly, a threshold change in `ICU.maude` changes the prototype's behavior without Java changes. The limits are a text-based connection to Maude that breaks if names change, no timing or concurrency, and no link between surgery and patient monitoring. It is a demonstration, not software for real patients.

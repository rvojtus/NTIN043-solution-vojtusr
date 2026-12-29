package icu;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Control software driven by the Maude model. This class holds no thresholds and
 * no control rules: it passes readings and commands to Maude and reports what
 * the model answers.
 */
public final class IcuController implements AutoCloseable {
    private static final Set<String> SURGERY_STEPS = Set.of("anaesthetise", "make-incision",
            "start-operating", "start-closing", "finish", "connection-lost",
            "connection-restored", "surgeon-resumes");
    private static final Pattern RESULT = Pattern.compile("(?m)^result \\w+: (.*)$");
    private static final Pattern COMPONENT = Pattern.compile("(\\w+)(?:\\(([^()]*)\\))?");

    private final MaudeSession maude;
    /** Status constants of each monitor at the start, taken from the model. */
    private final Map<Vital, String> initialStatus = new EnumMap<>(Vital.class);
    /** Current Maude term of each monitor. */
    private final Map<Vital, String> monitors = new EnumMap<>(Vital.class);
    private String operatingRoom;

    public IcuController(Path maudeHome, Path model) {
        maude = new MaudeSession(maudeHome, model);
        for (Vital vital : Vital.values()) {
            String term = reduce(vital.module, vital.operator + "Init");
            monitors.put(vital, term);
            initialStatus.put(vital, status(term));
        }
        operatingRoom = reduce("OPERATING-TABLE", "surgeryInit");
    }

    /** A sensor delivered a new value. */
    public void reading(Vital vital, int value) {
        String previous = monitors.get(vital);
        // A faulty monitor has no status left, so it restarts from the initial one.
        String status = previous.contains("(") ? status(previous) : initialStatus.get(vital);
        monitors.put(vital, reduce(vital.module, term(vital, value, status)));
    }

    /**
     * The nurse attended to an alert. Returns false if the model allows no such action.
     * Only the alert status is taken from the model: the value must come from the sensor.
     */
    public boolean acknowledge(Vital vital) {
        String current = monitors.get(vital);
        if (vital.nurseRule == null || !current.contains("(")) {
            return false;
        }
        String after = apply(vital.module, current, vital.nurseRule);
        if (after == null || status(after).equals(status(current))) {
            return false;
        }
        String value = current.substring(current.indexOf('(') + 1, current.indexOf(','));
        monitors.put(vital, reduce(vital.module, term(vital, Integer.parseInt(value), status(after))));
        return true;
    }

    /** Performs a surgery step if the model allows it in the current state. */
    public boolean surgery(String step) {
        if (!SURGERY_STEPS.contains(step)) {
            throw new IllegalArgumentException("Unknown surgery step: " + step);
        }
        String after = apply("OPERATING-TABLE", operatingRoom, step);
        if (after == null) {
            return false;
        }
        operatingRoom = after;
        return true;
    }

    public String monitor(Vital vital) {
        return monitors.get(vital);
    }

    public String operatingRoom() {
        return operatingRoom;
    }

    /** What staff and devices have to do now, derived from the model's state. */
    public List<String> actions() {
        var actions = new ArrayList<String>();
        for (Vital vital : Vital.values()) {
            String term = monitors.get(vital);
            String name = vital.name().toLowerCase();
            if (term.equals(vital.operator + "Fault")) {
                actions.add("CHECK SENSOR: " + name);
                continue;
            }
            var args = List.of(status(term).split(", "));
            if (args.stream().anyMatch(a -> a.endsWith("Alert") && !a.startsWith("no"))) {
                actions.add("CALL NURSE: " + name);
            }
            if (args.contains("dropperOn")) {
                actions.add("DROPPER ON");
            }
            if (args.contains("ventilatorOn")) {
                actions.add("VENTILATOR ON");
            }
        }
        return actions;
    }

    @Override
    public void close() {
        maude.close();
    }

    private static String term(Vital vital, int value, String status) {
        return vital.operator + "(" + value + ", " + status + ")";
    }

    /** All arguments after the first one, e.g. "noPressureAlert, dropperOff". */
    private static String status(String term) {
        var match = COMPONENT.matcher(term);
        if (!match.matches() || match.group(2) == null) {
            throw new IllegalStateException("Unexpected term from Maude: " + term);
        }
        String args = match.group(2);
        return args.substring(args.indexOf(", ") + 2);
    }

    private String reduce(String module, String term) {
        String result = result(maude.run("red in " + module + " : " + term + " ."));
        if (result == null) {
            throw new IllegalStateException("Maude could not reduce: " + term);
        }
        return result;
    }

    /** Applies one labelled rule of the model; null if it is not applicable. */
    private String apply(String module, String term, String rule) {
        return result(maude.run("srew in " + module + " : " + term + " using " + rule + " ."));
    }

    private static String result(String output) {
        if (output.contains("Warning:")) {
            throw new IllegalStateException("Maude rejected a command:\n" + output);
        }
        var match = RESULT.matcher(output);
        return match.find() ? match.group(1).trim() : null;
    }
}

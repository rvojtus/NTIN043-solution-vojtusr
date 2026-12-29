package icu;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;

/** Console front end: sensor readings and commands are typed or piped in. */
public final class Main {
    private static final String HELP = """
            bp|spo2|pain|hr|temp <integer>   sensor reading
            ack bp|pain|hr|temp              nurse attended to an alert
            surgery <step>                   anaesthetise, make-incision, start-operating,
                                             start-closing, finish, connection-lost,
                                             connection-restored, surgeon-resumes
            quit""";

    public static void main(String[] args) throws IOException {
        var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        try (var icu = new IcuController(maudeHome(), Path.of(System.getProperty("icu.model", "../ICU.maude")))) {
            System.out.println(HELP);
            for (String line = input.readLine(); line != null; line = input.readLine()) {
                var words = line.strip().split("\\s+");
                if (words[0].isEmpty() || words[0].startsWith("#")) {
                    continue;
                }
                if (words[0].equals("quit")) {
                    break;
                }
                System.out.println("> " + line.strip());
                handle(icu, words);
            }
        }
    }

    private static void handle(IcuController icu, String[] words) {
        try {
            if (words.length != 2) {
                System.out.println(HELP);
            } else if (words[0].equals("surgery")) {
                System.out.println(icu.surgery(words[1]) ? "  " + icu.operatingRoom() : "  REFUSED by the model");
            } else if (words[0].equals("ack")) {
                System.out.println(icu.acknowledge(vital(words[1])) ? "  acknowledged" : "  nothing to acknowledge");
                System.out.println("  actions: " + icu.actions());
            } else {
                var vital = vital(words[0]);
                icu.reading(vital, Integer.parseInt(words[1]));
                System.out.println("  " + icu.monitor(vital));
                System.out.println("  actions: " + icu.actions());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("  invalid input: " + e.getMessage());
        }
    }

    private static Vital vital(String command) {
        return Arrays.stream(Vital.values()).filter(v -> v.command.equals(command)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown vital sign " + command));
    }

    static Path maudeHome() {
        String home = System.getenv("MAUDE_HOME");
        return home != null ? Path.of(home)
                : Path.of(System.getProperty("user.home"), "Downloads", "Maude-3.5.1-macos-arm64");
    }
}

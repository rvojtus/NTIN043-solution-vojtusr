package icu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** A running Maude interpreter with the ICU model loaded. */
final class MaudeSession implements AutoCloseable {
    private static final String END = "result String: \"__END__\"";

    private final Process process;
    private final BufferedWriter in;
    private final BufferedReader out;

    MaudeSession(Path maudeHome, Path model) {
        if (!Files.isReadable(model)) {
            throw new IllegalStateException("Model not found: " + model.toAbsolutePath());
        }
        try {
            var builder = new ProcessBuilder(maudeHome.resolve("maude").toString(),
                    "-no-banner", "-no-wrap", model.toString());
            builder.environment().put("MAUDE_LIB", maudeHome.toString());
            builder.redirectErrorStream(true);
            process = builder.start();
            in = process.outputWriter(StandardCharsets.UTF_8);
            out = process.inputReader(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot start Maude in " + maudeHome, e);
        }
        // Loading runs the model's own checks: never control anything with a broken model.
        String loading = run("set show timing off .\nset show stats off .");
        if (loading.contains("Warning:") || loading.contains("result Bool: false")
                || loading.contains("counterexample")) {
            close();
            throw new IllegalStateException("The model failed to load or verify:\n" + loading);
        }
    }

    /** Runs Maude commands and returns everything they printed. */
    String run(String commands) {
        try {
            in.write(commands + "\nred in STRING : \"__END__\" .\n");
            in.flush();
            var output = new StringBuilder();
            for (String line = out.readLine(); line != null; line = out.readLine()) {
                if (line.equals(END)) {
                    return output.toString();
                }
                output.append(line).append('\n');
            }
            throw new IllegalStateException("Maude stopped unexpectedly:\n" + output);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void close() {
        process.destroy();
    }
}

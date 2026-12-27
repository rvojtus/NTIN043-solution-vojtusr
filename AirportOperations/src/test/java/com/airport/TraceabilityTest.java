package com.airport;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.airport.spec.Models;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** Compares the names declared in airport.als with the @Models annotations. */
class TraceabilityTest {
	private static final Pattern DECLARATION = Pattern.compile(
			"(?m)^(?:(?:abstract|one) )*(?:sig|fact|pred|fun) +(\\w+(?:, *\\w+)*)");

	@Test
	void everyModelElementIsImplemented() throws Exception {
		var missing = declared();
		missing.removeAll(implemented());
		assertEquals(Set.of(), missing, "in the model but not in the code");
	}

	@Test
	void codeRefersOnlyToExistingElements() throws Exception {
		var stale = implemented();
		stale.removeAll(declared());
		assertEquals(Set.of(), stale, "in the code but not in the model");
	}

	private static Set<String> declared() throws IOException {
		var names = new TreeSet<String>();
		var matcher = DECLARATION.matcher(Files.readString(Path.of("airport.als")));
		while (matcher.find()) {
			names.addAll(Arrays.asList(matcher.group(1).split(", *")));
		}
		return names;
	}

	private static Set<String> implemented() throws IOException, ClassNotFoundException, URISyntaxException {
		var names = new TreeSet<String>();
		var root = Path.of(Models.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		try (var files = Files.walk(root)) {
			for (var file : files.filter(f -> f.toString().endsWith(".class")).toList()) {
				var className = root.relativize(file).toString().replace(".class", "").replace('/', '.');
				var type = Class.forName(className);
				add(names, type.getAnnotation(Models.class));
				for (var method : type.getDeclaredMethods()) {
					add(names, method.getAnnotation(Models.class));
				}
			}
		}
		return names;
	}

	private static void add(Set<String> names, Models annotation) {
		if (annotation != null) {
			names.addAll(Arrays.asList(annotation.value()));
		}
	}
}

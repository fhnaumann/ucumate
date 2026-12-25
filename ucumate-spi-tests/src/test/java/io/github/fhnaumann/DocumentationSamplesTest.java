package io.github.fhnaumann;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Compiles (but does not run) every Java sample in the readme and the documentation, so they can't drift away from the
 * actual API.
 *
 * @author Felix Naumann
 */
public class DocumentationSamplesTest {

    private static final Path PROJECT_ROOT = Path.of("..");

    /**
     * Samples are method bodies without imports. The fields are the variables that samples use without declaring them.
     */
    private static final String TEMPLATE = """
            import io.github.fhnaumann.*;
            import io.github.fhnaumann.configuration.*;
            import io.github.fhnaumann.funcs.*;
            import io.github.fhnaumann.funcs.CanonicalizerService.*;
            import io.github.fhnaumann.funcs.ConverterService.*;
            import io.github.fhnaumann.funcs.ValidatorService.*;
            import io.github.fhnaumann.funcs.printer.*;
            import io.github.fhnaumann.model.*;
            import io.github.fhnaumann.model.UCUMExpression.*;
            import io.github.fhnaumann.model.special.*;
            import io.github.fhnaumann.persistence.*;
            import io.github.fhnaumann.providers.*;
            import java.sql.*;
            import javax.sql.DataSource;
            import java.util.*;

            class Sample {
                UCUMService ucumService;
                String jdbcUrl, username, password;

                void sample() throws Exception {
            %s
                }
            }
            """;

    private record Sample(String location, String code) {}

    @TempDir
    private Path outputDir;

    @TestFactory
    public Stream<DynamicTest> test_java_samples_compile() throws IOException {
        List<Sample> samples = new ArrayList<>(readSamples(PROJECT_ROOT.resolve("readme.md")));
        try (Stream<Path> docs = Files.list(PROJECT_ROOT.resolve("docs"))) {
            for (Path doc : docs.filter(path -> path.toString().endsWith(".md")).sorted().toList()) {
                samples.addAll(readSamples(doc));
            }
        }
        assertThat(samples).isNotEmpty();

        return samples.stream().map(sample -> DynamicTest.dynamicTest(sample.location(), () ->
                assertThat(compile(sample)).as("Compile errors in %s", sample.location()).isEmpty()));
    }

    private static List<Sample> readSamples(Path markdownFile) throws IOException {
        List<Sample> samples = new ArrayList<>();
        List<String> lines = Files.readAllLines(markdownFile);
        for (int start = 0; start < lines.size(); start++) {
            if (!lines.get(start).strip().equals("```java")) {
                continue;
            }
            int end = start + 1;
            while (!lines.get(end).strip().equals("```")) {
                end++;
            }
            String location = "%s:%d".formatted(PROJECT_ROOT.relativize(markdownFile), start + 1);
            samples.add(new Sample(location, String.join("\n", lines.subList(start + 1, end))));
            start = end;
        }
        return samples;
    }

    private List<String> compile(Sample sample) throws IOException {
        JavaFileObject source = new SimpleJavaFileObject(URI.create("string:///Sample.java"), JavaFileObject.Kind.SOURCE) {
            @Override
            public CharSequence getCharContent(boolean ignoreEncodingErrors) {
                return TEMPLATE.formatted(sample.code());
            }
        };
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        List<String> options = List.of("-proc:none", "-classpath", System.getProperty("java.class.path"), "-d", outputDir.toString());
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null)) {
            compiler.getTask(null, fileManager, diagnostics, options, null, List.of(source)).call();
        }
        return diagnostics.getDiagnostics().stream()
                .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                .map(Diagnostic::toString)
                .toList();
    }
}

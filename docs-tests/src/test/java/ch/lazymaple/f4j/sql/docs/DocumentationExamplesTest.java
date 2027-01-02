package ch.lazymaple.f4j.sql.docs;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The Java examples that the users of the library copy from its guides and its Javadoc.
 * <p>
 * An example can use {@code connection}, {@code dataSource}, {@code registry}, {@code dsl} and {@code mysql} without
 * declaring them; in the Javadoc of a plugin, {@code dsl} is the DSL of its dialect. When a block holds more than one
 * example, each starts with a comment after an empty line. In the Javadoc the examples are the {@code <pre>} blocks
 * that hold a {@code @code} tag: a plain one is not Java.
 */
class DocumentationExamplesTest {

    @TempDir
    private static Path classes;

    @ParameterizedTest
    @MethodSource({"guideExamples", "javadocExamples"})
    void javaBlock_shouldCompile(JavaBlock javaBlock) {
        final List<String> errors = javaBlock.compilationErrors(classes);

        assertThat(errors).isEmpty();
    }

    private static Stream<JavaBlock> guideExamples() {
        return Stream.of(
                        "README.md",
                        "core/README.md",
                        "docs/DSL_USAGE_GUIDE.md",
                        "plugins/mysql/README.md",
                        "plugins/postgresql/README.md")
                .flatMap(JavaBlock::ofGuide)
                .filter(javaBlock -> !javaBlock.code().startsWith("module "));
    }

    private static Stream<JavaBlock> javadocExamples() {
        return Stream.of(
                        Map.entry("core", "DSL"),
                        Map.entry("plugins/mysql", "MysqlDSL"),
                        Map.entry("plugins/postgresql", "PostgreSqlDSL"))
                .flatMap(module -> javaSources(Path.of("..", module.getKey(), "src/main/java"))
                        .flatMap(source -> JavaBlock.ofJavadoc(source, module.getValue())));
    }

    private static Stream<Path> javaSources(Path directory) {
        try (Stream<Path> paths = Files.walk(directory)) {
            return paths.filter(path -> path.toString().endsWith(".java")).sorted().toList().stream();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private record JavaBlock(String document, long line, String dslType, String code) {

        private static final Pattern GUIDE_BLOCK =
                Pattern.compile("^```java\\n(.*?)^```$", Pattern.MULTILINE | Pattern.DOTALL);

        private static final Pattern JAVADOC_BLOCK =
                Pattern.compile("<pre>\\{@code\\n(.*?)^[ \\t]*\\* ?\\}</pre>", Pattern.MULTILINE | Pattern.DOTALL);

        private static final Pattern JAVADOC_MARGIN = Pattern.compile("^[ \\t]*\\* ?", Pattern.MULTILINE);

        private static final Pattern TYPE_DECLARATION = Pattern.compile("^public (class|enum|interface|record) ");

        private static final String BEFORE_THE_CODE = """
                import java.sql.*;
                import java.time.*;
                import java.util.*;
                import javax.sql.DataSource;
                import ch.lazymaple.f4j.sql.*;
                import ch.lazymaple.f4j.sql.ast.SqlSyntax;
                import ch.lazymaple.f4j.sql.ast.TableIdentifier;
                import ch.lazymaple.f4j.sql.ast.ddl.*;
                import ch.lazymaple.f4j.sql.ast.dml.*;
                import ch.lazymaple.f4j.sql.ast.expression.*;
                import ch.lazymaple.f4j.sql.ast.function.*;
                import ch.lazymaple.f4j.sql.ast.predicate.*;
                import ch.lazymaple.f4j.sql.ast.query.*;
                import ch.lazymaple.f4j.sql.dsl.*;
                import ch.lazymaple.f4j.sql.hook.*;
                import ch.lazymaple.f4j.sql.mysql.*;
                import ch.lazymaple.f4j.sql.plugin.*;
                import ch.lazymaple.f4j.sql.plugin.standard.*;
                import ch.lazymaple.f4j.sql.postgresql.*;
                import ch.lazymaple.f4j.sql.render.*;
                import ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax;
                %s
                class Examples {
                    Connection connection;
                    DataSource dataSource;
                    DSLRegistry registry;
                    %s dsl;
                    MysqlDSL mysql;
                """;

        private static final String BEFORE_THE_STATEMENTS = """
                    void examples() throws Exception {
                        {
                """;

        private static final String AFTER_THE_STATEMENTS = """
                        }
                    }
                }
                """;

        static Stream<JavaBlock> ofGuide(String document) {
            return of(Path.of("..", document), GUIDE_BLOCK, "DSL", Function.identity());
        }

        static Stream<JavaBlock> ofJavadoc(Path source, String dslType) {
            return of(
                    source,
                    JAVADOC_BLOCK,
                    dslType,
                    comment -> JAVADOC_MARGIN.matcher(comment).replaceAll(""));
        }

        private static Stream<JavaBlock> of(
                Path document, Pattern javaBlock, String dslType, Function<String, String> toCode) {
            final String text = read(document);
            return javaBlock
                    .matcher(text)
                    .results()
                    .map(block -> new JavaBlock(
                            Path.of("..").relativize(document).toString(),
                            text.substring(0, block.start(1)).lines().count() + 1,
                            dslType,
                            toCode.apply(block.group(1))));
        }

        private static String read(Path path) {
            try {
                return Files.readString(path);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }

        List<String> compilationErrors(Path classes) {
            final String imports =
                    code.lines().filter(line -> line.startsWith("import ")).collect(Collectors.joining(" "));
            final String body = code.replaceAll("(?m)^import .*$", "");
            final boolean declaresAType =
                    TYPE_DECLARATION.matcher(body.stripLeading()).find();
            final String beforeTheCode =
                    BEFORE_THE_CODE.formatted(imports, dslType) + (declaresAType ? "" : BEFORE_THE_STATEMENTS);
            final String source = declaresAType
                    ? beforeTheCode + body + "}"
                    : beforeTheCode + body.replace("\n\n//", "\n} {\n//") + AFTER_THE_STATEMENTS;
            final JavaSource javaSource = new JavaSource(source);
            final DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();

            ToolProvider.getSystemJavaCompiler()
                    .getTask(
                            null,
                            null,
                            diagnostics,
                            List.of("-proc:none", "-d", classes.toString()),
                            null,
                            List.of(javaSource))
                    .call();

            final long linesBeforeTheCode = beforeTheCode.lines().count();
            return diagnostics.getDiagnostics().stream()
                    .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                    .map(diagnostic -> "%s:%d %s"
                            .formatted(
                                    document,
                                    line + diagnostic.getLineNumber() - linesBeforeTheCode - 1,
                                    diagnostic.getMessage(Locale.ENGLISH)))
                    .toList();
        }

        @Override
        public String toString() {
            return document + ":" + line;
        }
    }

    private static final class JavaSource extends SimpleJavaFileObject {

        private final String code;

        private JavaSource(String code) {
            super(URI.create("string:///Examples.java"), Kind.SOURCE);
            this.code = code;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return code;
        }
    }
}

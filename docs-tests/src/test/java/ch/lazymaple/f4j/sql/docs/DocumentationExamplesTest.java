package ch.lazymaple.f4j.sql.docs;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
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
 * The Java examples that the users of the library copy from its documentation.
 * <p>
 * An example can use {@code connection}, {@code dataSource}, {@code registry}, {@code dsl} and {@code mysql} without
 * declaring them. When a block holds more than one example, each starts with a comment after an empty line.
 */
class DocumentationExamplesTest {

    @TempDir
    private static Path classes;

    @ParameterizedTest
    @MethodSource("javaBlocks")
    void javaBlock_shouldCompile(JavaBlock javaBlock) {
        final List<String> errors = javaBlock.compilationErrors(classes);

        assertThat(errors).isEmpty();
    }

    private static Stream<JavaBlock> javaBlocks() {
        return Stream.of(
                        "README.md",
                        "core/README.md",
                        "docs/DSL_USAGE_GUIDE.md",
                        "plugins/mysql/README.md",
                        "plugins/postgresql/README.md")
                .flatMap(JavaBlock::of)
                .filter(javaBlock -> !javaBlock.code().startsWith("module "));
    }

    private record JavaBlock(String document, long line, String code) {

        private static final Pattern JAVA_BLOCK =
                Pattern.compile("^```java\\n(.*?)^```$", Pattern.MULTILINE | Pattern.DOTALL);

        private static final String BEFORE_THE_CODE = """
                import java.sql.*;
                import java.time.*;
                import java.util.*;
                import javax.sql.DataSource;
                import ch.lazymaple.f4j.sql.ast.ddl.*;
                import ch.lazymaple.f4j.sql.ast.expression.*;
                import ch.lazymaple.f4j.sql.ast.function.*;
                import ch.lazymaple.f4j.sql.ast.predicate.*;
                import ch.lazymaple.f4j.sql.ast.query.*;
                import ch.lazymaple.f4j.sql.dsl.*;
                import ch.lazymaple.f4j.sql.mysql.*;
                %s
                class Examples {
                    Connection connection;
                    DataSource dataSource;
                    DSLRegistry registry;
                    DSL dsl;
                    MysqlDSL mysql;

                    void examples() throws Exception {
                        {
                """;

        private static final String AFTER_THE_CODE = """
                        }
                    }
                }
                """;

        static Stream<JavaBlock> of(String document) {
            final String text = read(Path.of("..", document));
            return JAVA_BLOCK
                    .matcher(text)
                    .results()
                    .map(block -> new JavaBlock(
                            document, text.substring(0, block.start(1)).lines().count() + 1, block.group(1)));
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
            final String separatedExamples =
                    code.replaceAll("(?m)^import .*$", "").replace("\n\n//", "\n} {\n//");
            final String beforeTheCode = BEFORE_THE_CODE.formatted(imports);
            final JavaSource javaSource = new JavaSource(beforeTheCode + separatedExamples + AFTER_THE_CODE);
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

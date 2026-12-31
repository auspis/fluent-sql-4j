package ch.lazymaple.f4j.sql.hook;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import ch.lazymaple.f4j.sql.ast.Statement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

class BuildHookTest {

    private String originalInternalErrorsEnabled;

    @BeforeEach
    void setUp() {
        originalInternalErrorsEnabled = System.getProperty(BuildHook.INTERNAL_ERRORS_ENABLED_PROPERTY);
        System.clearProperty(BuildHook.INTERNAL_ERRORS_ENABLED_PROPERTY);
    }

    @AfterEach
    void tearDown() {
        if (originalInternalErrorsEnabled == null) {
            System.clearProperty(BuildHook.INTERNAL_ERRORS_ENABLED_PROPERTY);
            return;
        }
        System.setProperty(BuildHook.INTERNAL_ERRORS_ENABLED_PROPERTY, originalInternalErrorsEnabled);
    }

    @Test
    void before() {
        BuildHook hook = new BuildHook() {
            @Override
            protected void doBefore(Statement statement) {
                throw new IllegalStateException("before-fail");
            }
        };

        Statement statement = Mockito.mock(Statement.class);

        assertThatCode(() -> hook.onStart(statement)).doesNotThrowAnyException();
    }

    @Test
    void onSuccess() {
        BuildHook hook = new BuildHook() {
            @Override
            protected void doOnSuccess(PreparedStatementSpec spec) {
                throw new IllegalStateException("success-fail");
            }
        };

        PreparedStatementSpec spec =
                new AstToPreparedStatementSpecVisitor().spec().build();

        assertThatCode(() -> hook.onSuccess(spec)).doesNotThrowAnyException();
    }

    @Test
    void onError() {
        BuildHook hook = new BuildHook() {
            @Override
            protected void doOnError(Exception error) {
                throw new IllegalStateException("error-fail");
            }
        };

        RuntimeException root = new RuntimeException("root");

        assertThatCode(() -> hook.onError(root)).doesNotThrowAnyException();
    }

    @Test
    void isNull() {
        assertThat(BuildHook.isNull(BuildHook.nullObject())).isTrue();
        assertThat(BuildHook.isNull(null)).isTrue();
    }

    @Test
    void internalErrorsLoggingDisabledByDefault() {
        assertThat(BuildHook.isInternalErrorsLoggingEnabled()).isFalse();
    }

    @Test
    void internalErrorsLoggingEnabledWhenPropertyIsTrue() {
        System.setProperty(BuildHook.INTERNAL_ERRORS_ENABLED_PROPERTY, "true");

        assertThat(BuildHook.isInternalErrorsLoggingEnabled()).isTrue();
    }

    @Test
    void internalErrorsLoggingDisabledWhenPropertyIsInvalid() {
        System.setProperty(BuildHook.INTERNAL_ERRORS_ENABLED_PROPERTY, "not-a-boolean");

        assertThat(BuildHook.isInternalErrorsLoggingEnabled()).isFalse();
    }
}

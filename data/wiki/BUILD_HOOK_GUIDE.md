# Build Hook Guide

This guide explains how to:

1. Enable SQL build logging.
2. Configure hooks programmatically (without system properties).
3. Create and activate custom `BuildHook` providers.

## Overview

Build hooks run during `PreparedStatementSpecFactory.create(...)`, around AST rendering.

Lifecycle callbacks:

- `onStart(statement)`
- `onSuccess(spec)`
- `onError(error)`

The hook base class uses a template method approach and swallows hook-internal errors so hook failures do not break SQL build flow.

## Configuration Modes

You can configure hooks in two complementary ways:

- Property-based + ServiceLoader discovery
- Programmatic injection via `DSLRegistry.create(BuildHookFactory)`

Both modes are valid and can be combined.

## Enable Built-In Logging Hook

The built-in provider is `LoggingBuildHookProvider`.

### Option A: Property-based configuration (ServiceLoader)

Use this when you want environment-driven configuration.

Supported properties:

- `f4j.sql.hooks.build.logging.enabled` (default: `false`)
- `f4j.sql.hooks.build.logging.level` (default: `DEBUG`)
- `f4j.sql.hooks.build.logging.includeParams` (default: `false`)
- `f4j.sql.hooks.build.internal-errors.enabled` (default: `false`)
  - When `true`, internal exceptions thrown by hook callbacks are logged at `ERROR`
    from the `BuildHook` template base class.

### Example (JVM args)

```bash
-Df4j.sql.hooks.build.logging.enabled=true \
-Df4j.sql.hooks.build.logging.level=INFO \
-Df4j.sql.hooks.build.logging.includeParams=true \
-Df4j.sql.hooks.build.internal-errors.enabled=true
```

Example with `System.setProperty(...)`:

Set properties before creating DSL/registry instances:

```java
System.setProperty("f4j.sql.hooks.build.logging.enabled", "true");
System.setProperty("f4j.sql.hooks.build.logging.level", "INFO");
System.setProperty("f4j.sql.hooks.build.logging.includeParams", "true");
System.setProperty("f4j.sql.hooks.build.internal-errors.enabled", "true");

DSLRegistry registry = DSLRegistry.createWithServiceLoader();
DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();
```

Note: in the ServiceLoader path, providers are loaded and configured once when
`ServiceLoaderBuildHookFactory` is created. Set system properties before creating
the factory/registry.

### Option B: Programmatic configuration (no system properties)

Use this when the host application wants explicit in-code wiring.

```java
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.hook.LoggingBuildHook;
import ch.lazymaple.f4j.sql.plugin.standard.StandardSQLDialectPlugin;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

BuildHookFactory loggingFactory = () -> new LoggingBuildHook(
    LoggerFactory.getLogger("sql-build"),
    Level.INFO,
    true
);

DSLRegistry registry = DSLRegistry.create(loggingFactory);
DSL dsl = registry.dslFor(StandardSQLDialectPlugin.DIALECT_NAME).orElseThrow();
```

### Option C: Combine SPI hooks and programmatic hooks

```java
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.hook.ServiceLoaderBuildHookFactory;

BuildHookFactory combined = BuildHookFactory.composite(
    new ServiceLoaderBuildHookFactory(),
    () -> new MetricsCounterHook(metricsRegistry)
);

DSLRegistry registry = DSLRegistry.create(combined);
```

## Create a Custom BuildHook Provider

### 1. Implement the hook

```java
package com.example.hooks;

import ch.lazymaple.f4j.sql.ast.Statement;
import ch.lazymaple.f4j.sql.hook.BuildHook;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public final class AuditBuildHook extends BuildHook {

    @Override
    protected void doBefore(Statement statement) {
        // custom audit start
    }

    @Override
    protected void doOnSuccess(PreparedStatementSpec spec) {
        // custom audit success
    }

    @Override
    protected void doOnError(Throwable error) {
        // custom audit failure
    }
}
```

### 2. Implement provider SPI (updated contract)

```java
package com.example.hooks;

import ch.lazymaple.f4j.sql.hook.BuildHook;
import ch.lazymaple.f4j.sql.hook.BuildHookProvider;
import java.util.Properties;

public final class AuditBuildHookProvider implements BuildHookProvider {

    private boolean enabled;

    @Override
    public String id() {
        return "audit";
    }

    @Override
    public int order() {
        return 200;
    }

    @Override
    public BuildHookProvider configure(Properties properties) {
        this.enabled = Boolean.parseBoolean(
                properties.getProperty("f4j.sql.hooks.build.audit.enabled", "false"));
        return this;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public BuildHook create() {
        return new AuditBuildHook();
    }
}
```

For purely programmatic providers, put all configuration in the constructor and leave `configure(Properties)` as default no-op.

### 3. Programmatic-only custom hook (no SPI registration)

If you do not need auto-discovery, you can skip `BuildHookProvider` entirely:

```java
BuildHookFactory factory = () -> new AuditBuildHook();
DSLRegistry registry = DSLRegistry.create(factory);
```

### 4. Register provider for classpath

Create this file in your module/JAR:

`META-INF/services/ch.lazymaple.f4j.sql.hook.BuildHookProvider`

With content:

```text
com.example.hooks.AuditBuildHookProvider
```

## Automatic Discovery

Yes: once your provider is correctly registered and your JAR is on the runtime classpath, it is discovered automatically via `ServiceLoader`.

No manual registry wiring is required.

On the **module path**, a provider in a module with its own `module-info.java` is loaded only if your application
`requires` that module, or Java is started with `--add-modules`.


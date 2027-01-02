# Notes

What is still to do. A point that is done is deleted.

## Before releasing 2.0.0

- Maven relocation: for each published artifact of `io.github.auspis.fluentsql4j` that users depend on (`core`,
  `api`, `spi`, `test-support`, `plugin-mysql`, `plugin-postgresql`), publish a relocation POM, version 2.0.0,
  that points to the new coordinates under `ch.lazymaple.f4j` (`test-support` points to `fluent-sql-4j-core`, whose test
  JAR has the helpers). The old namespace belongs to the old Maven Central
  account: publishing them needs its token, the new artifacts need that of the new account.
- Publish the security advisory on the day of the release. Its text is in `security-advisory.md`, a local file.

## Future developments

- MariaDB, as a dialect of its own that reuses the MySQL plugin. Tried with MariaDB 12.3.4: the SQL of the plugin works,
  except the options of `jsonValue` and `jsonQuery`, such as `returning(...)` and `defaultOnEmpty(...)`, which MariaDB
  does not have and which must be refused. Through the MySQL driver MariaDB says that its name is `MySQL`: only its
  version, such as `12.3.4-MariaDB-ubu2404`, tells it apart.


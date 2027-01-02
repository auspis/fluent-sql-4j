# Publish to Maven Central

A release is made with the tools of the maintainer, which set the version in every POM, write the release notes in
`docs/release-notes/`, then commit, push the tag `vX.Y.Z` and create the GitHub release.

## What the tag does

The tag starts `.github/workflows/release.yml`, which:

1. Checks that the tag and the version of the POMs are the same
2. Runs all the tests
3. Builds the release artifacts and signs them with GPG
4. Uploads them to the [Central Publishing Portal](https://central.sonatype.com/), which validates and publishes them

A published version can be neither changed nor deleted.

To try the upload without publishing, run the workflow by hand (GitHub → Actions → "Release to Maven Central" →
"Run workflow") with `releaseTag` and `autoPublish = false`, then **Drop** the upload in the
[deployments](https://central.sonatype.com/publishing/deployments) of the portal.

## Artifacts published by the release

The release publishes these modules and attached artifacts:

- `fluent-sql-4j-core`: main JAR, `-sources.jar`, `-javadoc.jar`, `-tests.jar` (the test helpers), module POM, and GPG signature (`.asc`).
- `fluent-sql-4j-mysql`: main JAR, `-sources.jar`, `-javadoc.jar`, module POM, and GPG signature (`.asc`).
- `fluent-sql-4j-postgresql`: main JAR, `-sources.jar`, `-javadoc.jar`, module POM, and GPG signature (`.asc`).
- `fluent-sql-4j-bom`: POM, without its parent, and GPG signature (`.asc`).
- `fluent-sql-4j-parent`: the root POM, and GPG signature (`.asc`).

`fluent-sql-4j-docs-tests` is built but never published: the root POM excludes it from the upload.

## Check the artifacts on your computer

The `release` profile builds what the release uploads. Up to `package` it neither signs nor uploads:

```bash
./mvnw -P release -DskipTests clean package

ls core/target/fluent-sql-4j-core-*.jar
ls plugins/mysql/target/fluent-sql-4j-mysql-*.jar plugins/postgresql/target/fluent-sql-4j-postgresql-*.jar
```

The root POM and the BOM have `packaging = pom`: Maven publishes their POM files, and no JAR.

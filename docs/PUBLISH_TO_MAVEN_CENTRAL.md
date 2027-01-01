**Publish to Maven Central**

As of June 30, 2025, OSSRH (Sonatype Open Source Repository Hosting) has reached end-of-life. This project now publishes via the **Central Publishing Portal** (https://central.sonatype.com/).

## Setup

### 1. Generate a Central Portal User Token

1. Log in to [Central Portal](https://central.sonatype.com/) with the account that owns the `ch.lazymaple.f4j` namespace
2. Go to "View Account" → "Generate User Token"
3. Save the token username and password

### 2. Set Repository Secrets in GitHub

Set these secrets in *Settings → Secrets and variables → Actions*. The token must be of the account that owns the
namespace: replace the old secrets before tagging 2.0.0.

- `CENTRAL_TOKEN_USERNAME` - User token username from step 1
- `CENTRAL_TOKEN_PASSWORD` - User token password from step 1
- `GPG_PRIVATE_KEY` (ASCII-armored) (use `scripts/generate-gpg-secrets.sh`)
- `GPG_PASSPHRASE` (if applicable) (see `scripts/generate-gpg-secrets.sh`)

## Release Workflow

### Default Behavior: Manual Publishing (Conservative)

By default, the release workflow uploads and validates artifacts without automatically publishing them. This allows for review before they go public to Maven Central.

**Option 1: Push a tag (automatic trigger, manual review)**

```bash
scripts/publish-new-version.sh
```

The script asks for the new version, sets it in every POM, writes the release notes in `docs/release-notes/`, then
commits, tags (`vX.Y.Z`) and pushes, asking for confirmation.

The tag starts `.github/workflows/release.yml`, which:
1. Checks that the tag and the version of the POMs are the same
2. Runs all the tests
3. Builds the release artifacts and signs them with GPG
4. Uploads them to the Central Publishing Portal, which validates them
5. **Stops**: review them at https://central.sonatype.com/publishing/deployments, then click "Publish"

**Option 2: Manual workflow dispatch (manual review)**

Go to GitHub → Actions → "Release to Maven Central" → "Run workflow" → Set `releaseTag` to the tag, such as `v2.0.0`, and `autoPublish = false` → "Run workflow"

This gives you the same result as pushing a tag: artifacts are uploaded and validated, waiting for manual publishing.

### Auto-Publishing to Maven Central

**Option 3: Auto-publish via workflow dispatch**

Go to GitHub → Actions → "Release to Maven Central" → "Run workflow" → Set `releaseTag` to the tag, such as `v2.0.0`, and `autoPublish = true` → "Run workflow"

This will:
1. Build and upload artifacts
2. Validate the bundle
3. Automatically publish to Maven Central (no manual review)
4. Artifacts appear on Maven Central after ~10 minutes

---

## How the Release Workflow Works

The workflow is configured with two trigger modes:

1. **Tag push** (`git push` with a tag matching `v*.*.*`):
   - Automatic trigger (no manual action needed)
   - Uses `autoPublish = false` (default)
   - Artifacts are uploaded and validated, waiting for manual publishing
2. **Manual dispatch** (GitHub Actions UI):
   - Manual trigger via "Run workflow" button
   - User chooses `autoPublish = true` or `false`
   - Control over manual vs. automatic publishing

The Maven command parameter `-DautoPublish` controls the Central Publishing Plugin behavior:
- `false`: Artifacts uploaded and validated; you publish manually via https://central.sonatype.com/publishing/deployments (conservative, recommended)
- `true`: Artifacts uploaded, validated, and automatically published (immediate release)

---

**Artifacts published by the release**

The release publishes these modules and attached artifacts:

- `fluent-sql-4j-core`: main JAR, `-sources.jar`, `-javadoc.jar`, `-tests.jar` (the test helpers), module POM, and GPG signature (`.asc`).
- `fluent-sql-4j-mysql`: main JAR, `-sources.jar`, `-javadoc.jar`, module POM, and GPG signature (`.asc`).
- `fluent-sql-4j-postgresql`: main JAR, `-sources.jar`, `-javadoc.jar`, module POM, and GPG signature (`.asc`).
- `fluent-sql-4j-bom`: POM, without its parent, and GPG signature (`.asc`).
- `fluent-sql-4j-parent`: the root POM, and GPG signature (`.asc`).

`fluent-sql-4j-docs-tests` is built but never published: the root POM excludes it from the upload.

**Check the artifacts on your computer**

The `release` profile builds what the release uploads. Up to `package` it neither signs nor uploads:

```bash
./mvnw -P release -DskipTests clean package

ls core/target/fluent-sql-4j-core-*.jar
ls plugins/mysql/target/fluent-sql-4j-mysql-*.jar plugins/postgresql/target/fluent-sql-4j-postgresql-*.jar
```

The root POM and the BOM have `packaging = pom`: Maven publishes their POM files, and no JAR.

**Notes**

- The CI release workflow config in `.github/workflows/release.yml` runs `./mvnw clean verify`, then `./mvnw -B -DskipTests -DautoPublish=<value> deploy -P release`, and uses `actions/setup-java` to configure Central Portal credentials and GPG signing.
- Source and Javadoc jars are attached via the source/javadoc plugins configured in the parent POM. GPG signatures (`.asc`) are produced during the verify phase when signing is enabled (CI supplies the GPG key).
- By default, `autoPublish=false`, which provides a conservative manual-review approach.
- **OSSRH has been sunset as of June 30, 2025.** This project now uses the Central Publishing Portal exclusively.

**References**

- [Central Publishing Portal Documentation](https://central.sonatype.org/)
- [Generate Portal User Token](https://central.sonatype.org/publish/generate-portal-token/)
- [Maven Publishing Guide](https://central.sonatype.org/publish/publish-portal-maven/)
- [OSSRH EOL Migration Guide](https://central.sonatype.org/pages/ossrh-eol/)


package ch.lazymaple.f4j.sql.plugin;

import org.semver4j.Semver;
import org.semver4j.range.RangeList;
import org.semver4j.range.RangeListFactory;

/**
 * Compares the version of a database with the range that a plugin supports: {@code "15.4"} is in {@code ">=15.0.0"}.
 *
 * @see <a href="https://github.com/npm/node-semver#ranges">The syntax of a range</a>
 */
final class SemVerUtil {

    private SemVerUtil() {}

    /**
     * Whether a version is in a range. Only the numbers at its start count, and a missing one is zero:
     * {@code "17.5 (Debian 17.5-1.pgdg13+1)"} is {@code 17.5.0}.
     *
     * @throws IllegalArgumentException if the version does not start with a number, or if the range is {@code null}
     */
    public static boolean matches(String version, String versionRange) {
        if (!isValidVersion(version) || versionRange == null) {
            throw new IllegalArgumentException(
                    "Invalid version or range: version='" + version + "', range='" + versionRange + "'");
        }
        return Semver.coerce(version).withClearedPreReleaseAndBuild().satisfies(versionRange);
    }

    /** Whether a version starts with a number, as in {@code "17.5"}, and not as in {@code "latest"}. */
    public static boolean isValidVersion(String version) {
        return version != null && version.matches("\\d.*") && Semver.coerce(version) != null;
    }

    /** Whether a text is a range, such as {@code ">=8.0.0"}, {@code "^8.0.0"} or {@code "8.0.35"}. */
    public static boolean isValidRange(String versionRange) {
        if (versionRange == null || versionRange.trim().isEmpty()) {
            return false;
        }
        RangeList rangeList = RangeListFactory.create(versionRange);
        return rangeList.get().size() > 0;
    }
}

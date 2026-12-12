package easvprojects.mytunes.util;

import java.time.Duration;

/**
 * Turns durations into the short text shown in the app, e.g. "3:07" or "1:02:45".
 */
public final class TimeFormatter {

    private static final String UNKNOWN = "--:--";

    /**
     * Utility class: no instances.
     */
    private TimeFormatter() {
    }

    /**
     * Formats a song length, or "--:--" when it is unknown.
     */
    public static String format(Duration duration) {
        if (duration == null || duration.isNegative()) {
            return UNKNOWN;
        }
        return formatSeconds(duration.toSeconds());
    }

    /**
     * Formats a number of seconds as m:ss, or h:mm:ss when it is an hour or more.
     */
    public static String formatSeconds(long totalSeconds) {
        if (totalSeconds < 0) {
            return UNKNOWN;
        }
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }

    /**
     * Describes a total play time in words, e.g. "1 hr 5 min" or "12 min".
     */
    public static String describe(Duration duration) {
        if (duration == null || duration.isZero() || duration.isNegative()) {
            return "0 min";
        }
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        if (hours > 0) {
            return hours + " hr " + minutes + " min";
        }
        return Math.max(1, minutes) + " min";
    }
}

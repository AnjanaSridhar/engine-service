package engine.roundup.utils;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class DateUtil {

    /** Start and end timestamps for a query range. */
    public record DateRange(String start, String end) {}

    public static String getTodayMinusDays(int number) {
        return DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmX")
                .withZone(ZoneOffset.UTC)
                .format(Instant.now().minus(number, ChronoUnit.DAYS));
    }

    public static String getToday() {
        return DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmX")
                .withZone(ZoneOffset.UTC)
                .format(Instant.now());
    }

    /**
     * Returns the date range to use for round-up queries.
     * If both from and to are non-empty, that range is returned
     * (and validated: from must be before or equal to to);
     * otherwise returns the last 7 days up to now.
     *
     * @throws IllegalArgumentException if both from and to are provided but from is after to
     */
    public static DateRange getDefaultDateRange(String from, String to) {
        if (from != null && !from.isBlank() && to != null && !to.isBlank()) {
            String start = from.trim();
            String end = to.trim();
            if (start.compareTo(end) > 0) {
                throw new IllegalArgumentException("'from' must be before or equal to 'to'");
            }
            return new DateRange(start, end);
        }
        return new DateRange(getTodayMinusDays(7), getToday());
    }
}
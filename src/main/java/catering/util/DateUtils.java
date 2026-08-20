package catering.util;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.time.Instant;
import java.time.ZoneId;

/**
 * Utility class for date handling in the catering application
 */
public class DateUtils {
    private static final Logger LOGGER = LogManager.getLogger(DateUtils.class);

    /**
     * Safely converts a SQLite Unix timestamp to a java.sql.Date
     *
     * @param rs         ResultSet to read from
     * @param columnName Name of the column containing the timestamp
     * @return A java.sql.Date object or null if conversion fails
     */
    public static Date getDateFromResultSet(ResultSet rs, String columnName) {
        try {
            Object value = rs.getObject(columnName);
            if (value == null) return null;
            if (value instanceof Number) {
                long timestamp = ((Number) value).longValue();
                // SQLite's unixepoch() stores seconds, while Java uses milliseconds.
                if (Math.abs(timestamp) < 100_000_000_000L) timestamp *= 1_000L;
                return normalizedDate(timestamp);
            }
            return safeValueOf(value.toString());
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "Error retrieving date from column " + columnName, ex);
        }
        return null;
    }

    /**
     * Safely converts any text representation to a java.sql.Date
     *
     * @param dateStr The date string to convert
     * @return A java.sql.Date or null if conversion fails
     */
    public static Date safeValueOf(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }

        try {
            // Try standard SQL date format
            return Date.valueOf(dateStr.trim());
        } catch (IllegalArgumentException ex) {
            try {
                // Try parsing as timestamp
                long timestamp = Long.parseLong(dateStr.trim());
                if (Math.abs(timestamp) < 100_000_000_000L) timestamp *= 1_000L;
                return normalizedDate(timestamp);
            } catch (NumberFormatException nfe) {
                LOGGER.warning("Failed to parse date string: " + dateStr);
                return null;
            }
        }
    }

    private static Date normalizedDate(long timestamp) {
        return Date.valueOf(Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalDate());
    }
}

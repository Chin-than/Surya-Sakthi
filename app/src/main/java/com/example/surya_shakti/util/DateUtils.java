// FILE: util/DateUtils.java
package com.example.surya_shakti.util;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class DateUtils {

    private DateUtils() {
        // Utility class — no instantiation
    }

    /**
     * Returns the Unix timestamp for midnight (00:00:00.000) of the given date.
     */
    public static long getStartOfDayTimestamp(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date == null ? new Date() : date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Returns the Unix timestamp for midnight of today.
     */
    public static long getStartOfDayTimestamp() {
        return getStartOfDayTimestamp(new Date());
    }

    /**
     * Returns the Unix timestamp for 23:59:59.999 of the given date.
     */
    public static long getEndOfDayTimestamp(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date == null ? new Date() : date);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTimeInMillis();
    }

    /**
     * Returns the Unix timestamp for end of today.
     */
    public static long getEndOfDayTimestamp() {
        return getEndOfDayTimestamp(new Date());
    }

    /**
     * Formats a timestamp as "14 Jul 2025"
     */
    public static String formatDisplayDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    /**
     * Formats a timestamp as "14/Jul"
     */
    public static String formatShortDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MMM", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }

    /**
     * Returns true if both timestamps fall on the same calendar day.
     */
    public static boolean isSameDay(long ts1, long ts2) {
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(ts1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTimeInMillis(ts2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR)
                && cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }
}

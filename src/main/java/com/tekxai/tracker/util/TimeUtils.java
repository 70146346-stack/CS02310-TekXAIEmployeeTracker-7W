package com.tekxai.tracker.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class TimeUtils {
    private TimeUtils() {}

    public static final long MINUTE = 60000L;
    public static final long HOUR = 60 * MINUTE;
    public static final long SHIFT_TARGET_MS = 8 * HOUR;

    public static String dateKey(long ms) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(ms));
    }

    public static String today() {
        return dateKey(System.currentTimeMillis());
    }

    public static String formatTime(long ms) {
        return new SimpleDateFormat("hh:mm a", Locale.US).format(new Date(ms));
    }

    private static Date parse(String key) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(key);
        } catch (ParseException e) {
            return new Date();
        }
    }

    public static String formatDay(String key) {
        return new SimpleDateFormat("EEE dd MMM", Locale.US).format(parse(key));
    }

    public static String formatLongDay(String key) {
        return new SimpleDateFormat("EEE, MMM dd", Locale.US).format(parse(key));
    }

    public static String formatMonth(String key) {
        return new SimpleDateFormat("MMMM yyyy", Locale.US).format(parse(key));
    }

    /** 73 minutes -> "1h 13m" */
    public static String duration(long ms) {
        long totalMin = ms / MINUTE;
        return (totalMin / 60) + "h " + (totalMin % 60) + "m";
    }

    public static String two(long v) {
        return v < 10 ? "0" + v : String.valueOf(v);
    }

    public static int minutesOfDay(long ms) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ms);
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    public static int parseHm(String hm) {
        String[] p = hm.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    public static long lateMinutes(long checkIn, String shiftStart) {
        int diff = minutesOfDay(checkIn) - parseHm(shiftStart);
        return Math.max(0, diff);
    }

    public static long daysInclusive(String start, String end) {
        long diff = parse(end).getTime() - parse(start).getTime();
        return Math.round(diff / 86400000.0) + 1;
    }

    /** Monday..Sunday range of the week, shifted by offset weeks. */
    public static String[] weekRange(int offset) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.WEEK_OF_YEAR, offset);
        int dow = c.get(Calendar.DAY_OF_WEEK);
        int diff = (dow == Calendar.SUNDAY) ? -6 : Calendar.MONDAY - dow;
        c.add(Calendar.DAY_OF_YEAR, diff);
        String start = dateKey(c.getTimeInMillis());
        c.add(Calendar.DAY_OF_YEAR, 6);
        String end = dateKey(c.getTimeInMillis());
        return new String[]{start, end};
    }

    public static String[] monthRange(int offset) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);
        c.add(Calendar.MONTH, offset);
        String start = dateKey(c.getTimeInMillis());
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        String end = dateKey(c.getTimeInMillis());
        return new String[]{start, end};
    }
}

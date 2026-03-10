package com.suitexen.fluffly.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtils {

    // Date format patterns
    public static final String PATTERN_DATE_DISPLAY = "dd MMM yyyy"; // 15 Jan 2024
    public static final String PATTERN_DATE_SHORT = "dd/MM/yyyy"; // 15/01/2024
    public static final String PATTERN_TIME_12H = "hh:mm a"; // 09:30 AM
    public static final String PATTERN_TIME_24H = "HH:mm"; // 09:30
    public static final String PATTERN_DATETIME = "dd MMM yyyy, hh:mm a"; // 15 Jan 2024, 09:30 AM
    public static final String PATTERN_DAY_MONTH = "dd MMM"; // 15 Jan

    // Format date to string
    public static String formatDate(Date date, String pattern) {
        if (date == null) return "";
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
        return sdf.format(date);
    }

    // Format timestamp to string
    public static String formatTimestamp(long timestamp, String pattern) {
        return formatDate(new Date(timestamp), pattern);
    }

    // Format date for display (e.g., "15 Jan 2024")
    public static String formatDateDisplay(Date date) {
        return formatDate(date, PATTERN_DATE_DISPLAY);
    }

    // Format date short (e.g., "15/01/2024")
    public static String formatDateShort(Date date) {
        return formatDate(date, PATTERN_DATE_SHORT);
    }

    // Format time (e.g., "09:30 AM")
    public static String formatTime(Date date) {
        return formatDate(date, PATTERN_TIME_12H);
    }

    // Get today's date at midnight
    public static Date getTodayStart() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    // Get today's date at end of day
    public static Date getTodayEnd() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    // Get timestamp for start of day
    public static long getStartOfDay(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    // Get timestamp for end of day
    public static long getEndOfDay(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTimeInMillis();
    }

    // Check if two dates are same day
    public static boolean isSameDay(Date date1, Date date2) {
        if (date1 == null || date2 == null) return false;

        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(date1);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    // Check if date is today
    public static boolean isToday(Date date) {
        return isSameDay(date, new Date());
    }

    // Check if date is tomorrow
    public static boolean isTomorrow(Date date) {
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        return isSameDay(date, tomorrow.getTime());
    }

    // Check if date is yesterday
    public static boolean isYesterday(Date date) {
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        return isSameDay(date, yesterday.getTime());
    }

    // Get relative date string (Today, Tomorrow, Yesterday, or formatted date)
    public static String getRelativeDateString(Date date) {
        if (date == null) return "";

        if (isToday(date)) {
            return "Today";
        } else if (isTomorrow(date)) {
            return "Tomorrow";
        } else if (isYesterday(date)) {
            return "Yesterday";
        } else {
            return formatDateDisplay(date);
        }
    }

    // Get days difference
    public static int getDaysDifference(Date date1, Date date2) {
        long diff = date2.getTime() - date1.getTime();
        return (int) (diff / (24 * 60 * 60 * 1000));
    }

    // Add days to date
    public static Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_YEAR, days);
        return calendar.getTime();
    }

    // Create date from year, month, day
    public static Date createDate(int year, int month, int day) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, day);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    // Get start of month
    public static long getStartOfMonth(int year, int month) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTimeInMillis();
    }

    // Get end of month
    public static long getEndOfMonth(int year, int month) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, year);
        calendar.set(Calendar.MONTH, month);
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH));
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTimeInMillis();
    }
}
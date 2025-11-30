package com.taskmanager.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;

public class DateFilterUtil {

    public static LocalDateTime[] getTodayRange() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.atTime(LocalTime.MAX);
        return new LocalDateTime[]{start, end};
    }

    public static LocalDateTime[] getWeekRange() {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = today.with(DayOfWeek.SUNDAY);
        LocalDateTime start = monday.atStartOfDay();
        LocalDateTime end = sunday.atTime(LocalTime.MAX);
        return new LocalDateTime[]{start, end};
    }

    public static LocalDateTime[] getMonthRange() {
        LocalDate today = LocalDate.now();
        LocalDate firstDay = today.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate lastDay = today.with(TemporalAdjusters.lastDayOfMonth());
        LocalDateTime start = firstDay.atStartOfDay();
        LocalDateTime end = lastDay.atTime(LocalTime.MAX);
        return new LocalDateTime[]{start, end};
    }

    public static LocalDateTime[] getDateRange(String period) {
        if (period == null || period.isBlank()) {
            return null;
        }

        return switch (period.toUpperCase()) {
            case "TODAY" -> getTodayRange();
            case "WEEK" -> getWeekRange();
            case "MONTH" -> getMonthRange();
            default -> null;
        };
    }
}

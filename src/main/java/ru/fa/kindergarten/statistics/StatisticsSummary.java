package ru.fa.kindergarten.statistics;

import java.time.LocalDate;

/**
 * Aggregate indicators displayed on the statistics page.
 * @param children total number of children
 * @param groups total number of kindergarten groups
 * @param users total number of registered accounts
 * @param attendanceMarks number of marks in the selected period
 * @param presentMarks number of marks recorded as present
 * @param attendancePercentage percentage of marks recorded as present
 * @param from first day of the inclusive date range
 * @param to last day of the inclusive date range
 */
public record StatisticsSummary(long children, long groups, long users, long attendanceMarks,
                                long presentMarks, double attendancePercentage,
                                LocalDate from, LocalDate to) {}

package ru.fa.kindergarten.attendance;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Validated input for an attendance record.
 * @param childId identifier of the selected child
 * @param date calendar day of attendance
 * @param status attendance status for the selected day
 * @param note optional attendance note
 */
public record AttendanceRequest(
        @NotNull @Positive Long childId,
        @NotNull @PastOrPresent LocalDate date,
        @NotNull AttendanceStatus status,
        @Size(max = 300) String note) {}

package ru.fa.kindergarten.attendance;

import java.time.LocalDate;

/**
 * API representation without exposing lazy persistence objects.
 * @param id identifier of the attendance mark
 * @param childId identifier of the selected child
 * @param childFullName display name of the child
 * @param date calendar day of attendance
 * @param status attendance status for the selected day
 * @param note optional attendance note
 */
public record AttendanceResponse(Long id, Long childId, String childFullName,
                                 LocalDate date, AttendanceStatus status, String note) {
    /**
     * Converts an attendance entity to a stable response.
     * @param attendance attendance entity to convert
     * @return attendance mark summary for the response
     */
    public static AttendanceResponse from(Attendance attendance) {
        return new AttendanceResponse(attendance.getId(), attendance.getChild().getId(),
                attendance.getChild().getLastName() + " " + attendance.getChild().getFirstName(),
                attendance.getDate(), attendance.getStatus(), attendance.getNote());
    }
}

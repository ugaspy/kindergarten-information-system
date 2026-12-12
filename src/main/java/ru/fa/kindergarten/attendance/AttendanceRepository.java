package ru.fa.kindergarten.attendance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/** Persistence operations for attendance records. */
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    /**
     * Checks whether a child already has a mark on the date.
     * @param childId identifier of the selected child
     * @param date calendar day of attendance
     * @return true if a mark already exists for the selected child and date
     */
    boolean existsByChildIdAndDate(Long childId, LocalDate date);
    /**
     * Checks for a second mark while editing an existing mark.
     * @param childId identifier of the selected child
     * @param date calendar day of attendance
     * @param id identifier of the attendance mark
     * @return true if another mark uses the selected child and date
     */
    boolean existsByChildIdAndDateAndIdNot(Long childId, LocalDate date, Long id);
    /**
     * Loads the journal in descending date and ascending family-name order.
     * @param from first day of the inclusive date range
     * @param to last day of the inclusive date range
     * @return marks inside the requested date range
     */
    List<Attendance> findByDateBetweenOrderByDateDescChildLastNameAsc(LocalDate from, LocalDate to);
    /**
     * Counts journal marks within an inclusive date range.
     * @param from first day of the inclusive date range
     * @param to last day of the inclusive date range
     * @return number of matching marks
     */
    long countByDateBetween(LocalDate from, LocalDate to);
    /**
     * Counts journal marks with the given status in an inclusive date range.
     * @param from first day of the inclusive date range
     * @param to last day of the inclusive date range
     * @param status attendance status for the selected day
     * @return number of matching marks
     */
    long countByDateBetweenAndStatus(LocalDate from, LocalDate to, AttendanceStatus status);
}

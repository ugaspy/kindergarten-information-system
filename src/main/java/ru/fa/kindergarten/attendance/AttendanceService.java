package ru.fa.kindergarten.attendance;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.kindergarten.child.Child;
import ru.fa.kindergarten.child.ChildRepository;
import ru.fa.kindergarten.common.ConflictException;
import ru.fa.kindergarten.common.ResourceNotFoundException;

import java.time.LocalDate;
import java.util.List;

/** Application service for the daily attendance journal. */
@Service
@Transactional(readOnly = true)
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final ChildRepository childRepository;

    /**
     * Creates the service for the daily journal.
     * @param attendanceRepository stores and queries daily marks
     * @param childRepository resolves the child referenced by a mark
     */
    public AttendanceService(AttendanceRepository attendanceRepository, ChildRepository childRepository) {
        this.attendanceRepository = attendanceRepository;
        this.childRepository = childRepository;
    }

    /**
     * Returns attendance for an inclusive range of at most one year.
     * @param from first day
     * @param to last day
     * @return matching marks in journal order
     * @throws IllegalArgumentException if the range is missing, reversed, or too long
     */
    public List<AttendanceResponse> findForPeriod(LocalDate from, LocalDate to) {
        validatePeriod(from, to);
        return attendanceRepository.findByDateBetweenOrderByDateDescChildLastNameAsc(from, to).stream()
                .map(AttendanceResponse::from)
                .toList();
    }

    /**
     * Loads a mark for editing.
     * @param id mark identifier
     * @return existing mark
     * @throws ResourceNotFoundException if the mark does not exist
     */
    public AttendanceResponse findById(long id) {
        return AttendanceResponse.from(requireAttendance(id));
    }

    /**
     * Creates one daily mark.
     * @param request child, date, status, and optional note
     * @return saved mark
     * @throws ConflictException if the child already has a mark for that date
     * @throws ResourceNotFoundException if the child does not exist
     */
    @Transactional
    public AttendanceResponse create(AttendanceRequest request) {
        if (attendanceRepository.existsByChildIdAndDate(request.childId(), request.date())) {
            throw new ConflictException("Посещаемость ребенка за эту дату уже отмечена");
        }
        Child child = requireChild(request.childId());
        Attendance attendance = new Attendance(child, request.date(), request.status(), request.note());
        return AttendanceResponse.from(attendanceRepository.save(attendance));
    }

    /**
     * Updates a mark while preserving uniqueness of child and date.
     * @param id identifier of the mark being edited
     * @param request replacement values
     * @return updated mark
     * @throws ConflictException if another mark already uses the selected child and date
     * @throws ResourceNotFoundException if the mark or child does not exist
     */
    @Transactional
    public AttendanceResponse update(long id, AttendanceRequest request) {
        Attendance attendance = requireAttendance(id);
        if (attendanceRepository.existsByChildIdAndDateAndIdNot(request.childId(), request.date(), id)) {
            throw new ConflictException("Посещаемость ребенка за эту дату уже отмечена");
        }
        attendance.update(requireChild(request.childId()), request.date(), request.status(), request.note());
        return AttendanceResponse.from(attendance);
    }

    /**
     * Deletes an existing mark.
     * @param id mark identifier
     * @throws ResourceNotFoundException if the mark does not exist
     */
    @Transactional
    public void delete(long id) {
        if (!attendanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Запись посещаемости не найдена");
        }
        attendanceRepository.deleteById(id);
    }

    private Child requireChild(long id) {
        return childRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ребенок не найден"));
    }

    private Attendance requireAttendance(long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Запись посещаемости не найдена"));
    }

    private void validatePeriod(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Некорректный период посещаемости");
        }
        if (from.plusYears(1).isBefore(to)) {
            throw new IllegalArgumentException("Период не должен превышать один год");
        }
    }
}

package ru.fa.kindergarten.attendance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.fa.kindergarten.child.Child;
import ru.fa.kindergarten.child.ChildRepository;
import ru.fa.kindergarten.common.ConflictException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for attendance journal rules. */
@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {
    @Mock AttendanceRepository attendanceRepository;
    @Mock ChildRepository childRepository;
    @InjectMocks AttendanceService service;

    @Test
    void createAttendanceForExistingChild() {
        LocalDate date = LocalDate.of(2026, 12, 11);
        Child child = child();
        AttendanceRequest request = new AttendanceRequest(7L, date, AttendanceStatus.PRESENT, "  вовремя  ");
        when(attendanceRepository.existsByChildIdAndDate(7L, date)).thenReturn(false);
        when(childRepository.findById(7L)).thenReturn(Optional.of(child));
        when(attendanceRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        AttendanceResponse response = service.create(request);

        assertEquals(AttendanceStatus.PRESENT, response.status());
        assertEquals("вовремя", response.note());
    }

    @Test
    void rejectDuplicateChildAndDate() {
        LocalDate date = LocalDate.of(2026, 12, 11);
        AttendanceRequest request = new AttendanceRequest(7L, date, AttendanceStatus.ABSENT, null);
        when(attendanceRepository.existsByChildIdAndDate(7L, date)).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.create(request));
        verify(childRepository, never()).findById(any());
        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void rejectReversedPeriod() {
        assertThrows(IllegalArgumentException.class, () -> service.findForPeriod(
                LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 11)));
        verify(attendanceRepository, never()).findByDateBetweenOrderByDateDescChildLastNameAsc(any(), any());
    }

    private Child child() {
        return new Child("Иван", "Иванов", LocalDate.of(2020, 5, 1),
                "Иванова Анна", "+79990000000", null);
    }
}

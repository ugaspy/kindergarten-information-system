package ru.fa.kindergarten.statistics;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.fa.kindergarten.account.UserAccountRepository;
import ru.fa.kindergarten.attendance.AttendanceRepository;
import ru.fa.kindergarten.attendance.AttendanceStatus;
import ru.fa.kindergarten.child.ChildRepository;
import ru.fa.kindergarten.group.KindergartenGroupRepository;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/** Unit tests for aggregate calculation rules. */
@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {
    @Mock ChildRepository childRepository;
    @Mock KindergartenGroupRepository groupRepository;
    @Mock UserAccountRepository userRepository;
    @Mock AttendanceRepository attendanceRepository;
    @InjectMocks StatisticsService service;

    @Test
    void calculateCountsAndRoundedAttendancePercentage() {
        LocalDate from = LocalDate.of(2026, 12, 1);
        LocalDate to = LocalDate.of(2026, 12, 11);
        when(childRepository.count()).thenReturn(30L);
        when(groupRepository.count()).thenReturn(2L);
        when(userRepository.count()).thenReturn(5L);
        when(attendanceRepository.countByDateBetween(from, to)).thenReturn(3L);
        when(attendanceRepository.countByDateBetweenAndStatus(from, to, AttendanceStatus.PRESENT)).thenReturn(2L);

        StatisticsSummary result = service.calculate(from, to);

        assertEquals(30L, result.children());
        assertEquals(66.7, result.attendancePercentage());
    }

    @Test
    void zeroMarksProduceZeroPercentage() {
        LocalDate date = LocalDate.of(2026, 12, 11);
        StatisticsSummary result = service.calculate(date, date);
        assertEquals(0.0, result.attendancePercentage());
    }

    @Test
    void rejectPeriodLongerThanYear() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(
                LocalDate.of(2025, 1, 1), LocalDate.of(2026, 1, 2)));
    }
}

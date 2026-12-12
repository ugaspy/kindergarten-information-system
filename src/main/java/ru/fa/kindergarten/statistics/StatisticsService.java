package ru.fa.kindergarten.statistics;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.kindergarten.account.UserAccountRepository;
import ru.fa.kindergarten.attendance.AttendanceRepository;
import ru.fa.kindergarten.attendance.AttendanceStatus;
import ru.fa.kindergarten.child.ChildRepository;
import ru.fa.kindergarten.group.KindergartenGroupRepository;

import java.time.LocalDate;

/** Calculates a small set of subject-specific aggregate indicators. */
@Service
@Transactional(readOnly = true)
public class StatisticsService {
    private final ChildRepository childRepository;
    private final KindergartenGroupRepository groupRepository;
    private final UserAccountRepository userRepository;
    private final AttendanceRepository attendanceRepository;

    /**
     * Creates the service with repositories used for aggregate queries.
     * @param childRepository repository for child records
     * @param groupRepository repository for kindergarten groups
     * @param userRepository repository for account counts
     * @param attendanceRepository repository for attendance records
     */
    public StatisticsService(ChildRepository childRepository, KindergartenGroupRepository groupRepository,
                             UserAccountRepository userRepository, AttendanceRepository attendanceRepository) {
        this.childRepository = childRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
    }

    /**
     * Calculates counts and attendance percentage for an inclusive period.
     * @param from first day of the inclusive date range
     * @param to last day of the inclusive date range
     * @return application totals and attendance percentages for the selected period
     */
    public StatisticsSummary calculate(LocalDate from, LocalDate to) {
        if (from == null || to == null || from.isAfter(to)) {
            throw new IllegalArgumentException("Некорректный период статистики");
        }
        if (from.plusYears(1).isBefore(to)) {
            throw new IllegalArgumentException("Период статистики не должен превышать один год");
        }
        long marks = attendanceRepository.countByDateBetween(from, to);
        long present = attendanceRepository.countByDateBetweenAndStatus(from, to, AttendanceStatus.PRESENT);
        double percentage = marks == 0 ? 0.0 : Math.round(present * 1000.0 / marks) / 10.0;
        return new StatisticsSummary(childRepository.count(), groupRepository.count(), userRepository.count(),
                marks, present, percentage, from, to);
    }
}

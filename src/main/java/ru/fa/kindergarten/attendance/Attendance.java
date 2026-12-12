package ru.fa.kindergarten.attendance;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import ru.fa.kindergarten.child.Child;

import java.time.LocalDate;

/** A child's attendance record for one calendar day. */
@Entity
@Table(name = "attendance_records", uniqueConstraints =
        @UniqueConstraint(name = "uq_attendance_child_date", columnNames = {"child_id", "attendance_date"}))
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private Child child;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttendanceStatus status;

    @Column(length = 300)
    private String note;

    /** Creates an empty instance for JPA. */
    protected Attendance() {}

    /**
     * Creates an attendance record.
     * @param child child associated with the record
     * @param date calendar day of attendance
     * @param status attendance status for the selected day
     * @param note optional attendance note
     */
    public Attendance(Child child, LocalDate date, AttendanceStatus status, String note) {
        update(child, date, status, note);
    }

    /**
     * Updates editable attendance data.
     * @param child child associated with the record
     * @param date calendar day of attendance
     * @param status attendance status for the selected day
     * @param note optional attendance note
     */
    public void update(Child child, LocalDate date, AttendanceStatus status, String note) {
        this.child = child;
        this.date = date;
        this.status = status;
        this.note = note == null || note.isBlank() ? null : note.trim();
    }

    /** {@return identifier of the attendance mark} */
    public Long getId() { return id; }
    /** {@return child associated with the record} */
    public Child getChild() { return child; }
    /** {@return calendar day of attendance} */
    public LocalDate getDate() { return date; }
    /** {@return attendance status for the selected day} */
    public AttendanceStatus getStatus() { return status; }
    /** {@return optional attendance note} */
    public String getNote() { return note; }
}

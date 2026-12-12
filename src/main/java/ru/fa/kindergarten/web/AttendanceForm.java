package ru.fa.kindergarten.web;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import ru.fa.kindergarten.attendance.AttendanceRequest;
import ru.fa.kindergarten.attendance.AttendanceResponse;
import ru.fa.kindergarten.attendance.AttendanceStatus;

import java.time.LocalDate;

/** Mutable Thymeleaf form for one daily attendance mark. */
public class AttendanceForm {
    @NotNull @Positive
    private Long childId;
    @NotNull @PastOrPresent @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date = LocalDate.now();
    @NotNull
    private AttendanceStatus status = AttendanceStatus.PRESENT;
    @Size(max = 300)
    private String note;

    /** Creates a form with today's date and present status. */
    public AttendanceForm() {}

    /**
     * Creates a prefilled form from a stable response object.
     * @param response attendance details to display
     * @return form populated from the supplied data
     */
    public static AttendanceForm from(AttendanceResponse response) {
        AttendanceForm form = new AttendanceForm();
        form.childId = response.childId();
        form.date = response.date();
        form.status = response.status();
        form.note = response.note();
        return form;
    }

    /**
     * Converts validated form data to a service request.
     * @return request populated from the bound form fields
     */
    public AttendanceRequest toRequest() {
        return new AttendanceRequest(childId, date, status, note);
    }

    /** {@return identifier of the selected child} */
    public Long getChildId() { return childId; }
    /**
     * Sets the identifier of the selected child in the form.
     * @param childId identifier of the selected child
     */
    public void setChildId(Long childId) { this.childId = childId; }
    /** {@return calendar day of attendance} */
    public LocalDate getDate() { return date; }
    /**
     * Sets the calendar day of attendance in the form.
     * @param date calendar day of attendance
     */
    public void setDate(LocalDate date) { this.date = date; }
    /** {@return attendance status for the selected day} */
    public AttendanceStatus getStatus() { return status; }
    /**
     * Sets the attendance status for the selected day in the form.
     * @param status attendance status for the selected day
     */
    public void setStatus(AttendanceStatus status) { this.status = status; }
    /** {@return optional attendance note} */
    public String getNote() { return note; }
    /**
     * Sets the optional attendance note in the form.
     * @param note optional attendance note
     */
    public void setNote(String note) { this.note = note; }
}

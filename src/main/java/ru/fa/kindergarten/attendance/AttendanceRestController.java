package ru.fa.kindergarten.attendance;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/** REST API for the attendance journal. */
@RestController
@RequestMapping("/api/attendance")
public class AttendanceRestController {
    private final AttendanceService service;

    /**
     * Creates the controller.
     * @param service service responsible for attendance mark operations
     */
    public AttendanceRestController(AttendanceService service) { this.service = service; }

    /**
     * Lists attendance for an inclusive period.
     * @param from first day of the inclusive date range
     * @param to last day of the inclusive date range
     * @return list of matching attendance mark entries
     */
    @GetMapping
    public List<AttendanceResponse> list(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.findForPeriod(from, to);
    }

    /**
     * Creates an attendance record.
     * @param request validated values submitted for the operation
     * @return created attendance mark returned by the service
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceResponse create(@Valid @RequestBody AttendanceRequest request) {
        return service.create(request);
    }

    /**
     * Updates an attendance record.
     * @param id identifier of the attendance mark
     * @param request validated values submitted for the operation
     * @return updated attendance mark returned by the service
     */
    @PutMapping("/{id}")
    public AttendanceResponse update(@PathVariable long id, @Valid @RequestBody AttendanceRequest request) {
        return service.update(id, request);
    }

    /**
     * Deletes an attendance record.
     * @param id identifier of the attendance mark
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { service.delete(id); }
}

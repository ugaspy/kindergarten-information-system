package ru.fa.kindergarten.web;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.kindergarten.attendance.AttendanceService;
import ru.fa.kindergarten.attendance.AttendanceStatus;
import ru.fa.kindergarten.child.ChildService;
import ru.fa.kindergarten.common.ConflictException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Server-rendered interface for the attendance journal. */
@Controller
@RequestMapping("/attendance")
public class AttendanceWebController {
    private final AttendanceService attendanceService;
    private final ChildService childService;

    /**
     * Creates the controller with attendance and child services.
     * @param attendanceService service for the attendance journal
     * @param childService service for child records
     */
    public AttendanceWebController(AttendanceService attendanceService, ChildService childService) {
        this.attendanceService = attendanceService;
        this.childService = childService;
    }

    /**
     * Displays journal entries for an inclusive date range.
     * @param from first day of the inclusive date range
     * @param to last day of the inclusive date range
     * @param model model populated for the template
     * @return template for the attendance mark list
     */
    @GetMapping
    public String list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {
        LocalDate safeTo = to == null ? LocalDate.now() : to;
        LocalDate safeFrom = from == null ? safeTo.minusDays(30) : from;
        model.addAttribute("records", attendanceService.findForPeriod(safeFrom, safeTo));
        model.addAttribute("from", safeFrom);
        model.addAttribute("to", safeTo);
        model.addAttribute("statusLabels", statusLabels());
        return "attendance/list";
    }

    /**
     * Opens the creation form.
     * @param model model populated for the template
     * @return template for the new attendance mark form
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        prepareForm(model, new AttendanceForm(), null);
        return "attendance/form";
    }

    /**
     * Creates a validated attendance mark.
     * @param form submitted form fields
     * @param result binding and validation results for the form
     * @param model model populated for the template
     * @param redirect attributes retained for the redirected request
     * @return form with validation feedback or redirect to the attendance mark list
     */
    @PostMapping
    public String create(@Valid @ModelAttribute("attendanceForm") AttendanceForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, form, null);
            return "attendance/form";
        }
        try {
            attendanceService.create(form.toRequest());
        } catch (ConflictException exception) {
            result.reject("attendance.conflict", exception.getMessage());
            prepareForm(model, form, null);
            return "attendance/form";
        }
        redirect.addFlashAttribute("message", "Посещаемость отмечена");
        return "redirect:/attendance";
    }

    /**
     * Opens a prefilled edit form.
     * @param id identifier of the attendance mark
     * @param model model populated for the template
     * @return template for the prefilled attendance mark form
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        prepareForm(model, AttendanceForm.from(attendanceService.findById(id)), id);
        return "attendance/form";
    }

    /**
     * Updates a validated attendance mark.
     * @param id identifier of the attendance mark
     * @param form submitted form fields
     * @param result binding and validation results for the form
     * @param model model populated for the template
     * @param redirect attributes retained for the redirected request
     * @return form with validation feedback or redirect to the attendance mark list
     */
    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @Valid @ModelAttribute("attendanceForm") AttendanceForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, form, id);
            return "attendance/form";
        }
        try {
            attendanceService.update(id, form.toRequest());
        } catch (ConflictException exception) {
            result.reject("attendance.conflict", exception.getMessage());
            prepareForm(model, form, id);
            return "attendance/form";
        }
        redirect.addFlashAttribute("message", "Запись посещаемости обновлена");
        return "redirect:/attendance";
    }

    /**
     * Deletes one journal entry.
     * @param id identifier of the attendance mark
     * @param redirect attributes retained for the redirected request
     * @return redirect to the attendance mark list
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        attendanceService.delete(id);
        redirect.addFlashAttribute("message", "Запись посещаемости удалена");
        return "redirect:/attendance";
    }

    private void prepareForm(Model model, AttendanceForm form, Long id) {
        model.addAttribute("attendanceForm", form);
        model.addAttribute("attendanceId", id);
        model.addAttribute("children", childService.findAllForSelection());
        model.addAttribute("statusLabels", statusLabels());
    }

    private Map<AttendanceStatus, String> statusLabels() {
        Map<AttendanceStatus, String> labels = new LinkedHashMap<>();
        labels.put(AttendanceStatus.PRESENT, "Присутствует");
        labels.put(AttendanceStatus.ABSENT, "Отсутствует");
        labels.put(AttendanceStatus.SICK, "Болеет");
        labels.put(AttendanceStatus.VACATION, "Отпуск");
        return labels;
    }
}

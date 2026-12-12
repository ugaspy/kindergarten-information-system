package ru.fa.kindergarten.web;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.fa.kindergarten.statistics.StatisticsService;

import java.time.LocalDate;

/** Server-rendered statistical summary. */
@Controller
@RequestMapping("/statistics")
public class StatisticsWebController {
    private final StatisticsService service;

    /**
     * Creates the controller.
     * @param service service that calculates period totals
     */
    public StatisticsWebController(StatisticsService service) { this.service = service; }

    /**
     * Displays aggregate values for a selected period.
     * @param from first day of the inclusive date range
     * @param to last day of the inclusive date range
     * @param model model populated for the template
     * @return statistics template with period totals
     */
    @GetMapping
    public String statistics(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Model model) {
        LocalDate safeTo = to == null ? LocalDate.now() : to;
        LocalDate safeFrom = from == null ? safeTo.minusDays(30) : from;
        model.addAttribute("summary", service.calculate(safeFrom, safeTo));
        return "statistics";
    }
}

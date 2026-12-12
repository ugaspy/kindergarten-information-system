package ru.fa.kindergarten.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Navigation and informational pages. */
@Controller
public class HomeController {

    /** Creates the home and author page controller. */
    public HomeController() {}
    /**
     * Opens the start page or the parent portal.
     * @param request current authenticated request
     * @return home view or parent redirect
     */
    @GetMapping("/")
    public String home(HttpServletRequest request) {
        return request.isUserInRole("PARENT") ? "redirect:/parent" : "home";
    }

    /**
     * Opens the mandatory author information page.
     * @return author information template
     */
    @GetMapping("/about")
    public String about() { return "about"; }
}

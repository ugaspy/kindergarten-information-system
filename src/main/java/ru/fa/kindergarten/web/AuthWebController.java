package ru.fa.kindergarten.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.kindergarten.account.UserAccountService;
import ru.fa.kindergarten.common.ConflictException;

/** Server-rendered authentication and parent registration pages. */
@Controller
public class AuthWebController {
    private final UserAccountService accountService;

    /**
     * Creates the controller with the account service.
     * @param accountService service that registers and manages accounts
     */
    public AuthWebController(UserAccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * Opens the login page.
     * @return login template
     */
    @GetMapping("/login")
    public String login() { return "login"; }

    /**
     * Opens an empty parent registration form.
     * @param model model populated for the template
     * @return registration form template
     */
    @GetMapping("/register")
    public String registration(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    /**
     * Validates and creates a parent account.
     * @param form submitted form fields
     * @param result binding and validation results for the form
     * @param redirect attributes retained for the redirected request
     * @return registration form on error or redirect to login on success
     */
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "register";
        }
        try {
            accountService.registerParent(form.toRequest());
        } catch (ConflictException exception) {
            result.reject("registration.conflict", exception.getMessage());
            return "register";
        }
        redirect.addFlashAttribute("registered", true);
        return "redirect:/login";
    }
}

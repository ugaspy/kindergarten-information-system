package ru.fa.kindergarten.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.ui.Model;
import ru.fa.kindergarten.account.Role;
import ru.fa.kindergarten.account.UserAccountService;
import ru.fa.kindergarten.common.ConflictException;

/** Administrator-only server-rendered account management interface. */
@Controller
@RequestMapping("/admin/users")
public class UserAdminWebController {
    private final UserAccountService service;

    /**
     * Creates the controller with the account service.
     * @param service service responsible for account operations
     */
    public UserAdminWebController(UserAccountService service) { this.service = service; }

    /**
     * Displays safe account summaries and available roles.
     * @param model model populated for the template
     * @return template for the account list
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", service.findAll());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    /**
     * Changes an account role or reports protection of the last administrator.
     * @param id identifier of the account
     * @param role application role
     * @param redirect attributes retained for the redirected request
     * @return redirect to the account administration page
     */
    @PostMapping("/{id}/role")
    public String changeRole(@PathVariable long id, @RequestParam Role role, RedirectAttributes redirect) {
        try {
            service.changeRole(id, role);
            redirect.addFlashAttribute("message", "Роль пользователя изменена");
        } catch (ConflictException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }

    /**
     * Enables or disables an account.
     * @param id identifier of the account
     * @param value whether the target account should be enabled
     * @param redirect attributes retained for the redirected request
     * @return redirect to the account administration page
     */
    @PostMapping("/{id}/enabled")
    public String changeEnabled(@PathVariable long id, @RequestParam boolean value,
                                RedirectAttributes redirect) {
        try {
            service.changeEnabled(id, value);
            redirect.addFlashAttribute("message", value ? "Учетная запись включена" : "Учетная запись отключена");
        } catch (ConflictException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/admin/users";
    }
}

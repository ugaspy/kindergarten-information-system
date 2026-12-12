package ru.fa.kindergarten.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.kindergarten.common.ConflictException;
import ru.fa.kindergarten.group.KindergartenGroupService;

/** Server-rendered CRUD interface for kindergarten groups. */
@Controller
@RequestMapping("/groups")
public class GroupWebController {
    private final KindergartenGroupService service;

    /**
     * Creates the controller.
     * @param service service responsible for kindergarten group operations
     */
    public GroupWebController(KindergartenGroupService service) { this.service = service; }

    /**
     * Displays all groups in a table.
     * @param model model populated for the template
     * @return template for the kindergarten group list
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("groups", service.findAll());
        return "groups/list";
    }

    /**
     * Opens the creation form.
     * @param model model populated for the template
     * @return template for the new kindergarten group form
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        prepareForm(model, new GroupForm(), null);
        return "groups/form";
    }

    /**
     * Creates a validated group.
     * @param form submitted form fields
     * @param result binding and validation results for the form
     * @param model model populated for the template
     * @param redirect attributes retained for the redirected request
     * @return form with validation feedback or redirect to the kindergarten group list
     */
    @PostMapping
    public String create(@Valid @ModelAttribute("groupForm") GroupForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, form, null);
            return "groups/form";
        }
        try {
            service.create(form.toRequest());
        } catch (ConflictException exception) {
            result.rejectValue("name", "group.name.conflict", exception.getMessage());
            prepareForm(model, form, null);
            return "groups/form";
        }
        redirect.addFlashAttribute("message", "Группа добавлена");
        return "redirect:/groups";
    }

    /**
     * Opens a prefilled edit form.
     * @param id identifier of the kindergarten group
     * @param model model populated for the template
     * @return template for the prefilled kindergarten group form
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        prepareForm(model, GroupForm.from(service.findById(id)), id);
        return "groups/form";
    }

    /**
     * Updates a validated group.
     * @param id identifier of the kindergarten group
     * @param form submitted form fields
     * @param result binding and validation results for the form
     * @param model model populated for the template
     * @param redirect attributes retained for the redirected request
     * @return form with validation feedback or redirect to the kindergarten group list
     */
    @PostMapping("/{id}")
    public String update(@PathVariable long id, @Valid @ModelAttribute("groupForm") GroupForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, form, id);
            return "groups/form";
        }
        try {
            service.update(id, form.toRequest());
        } catch (ConflictException exception) {
            result.rejectValue("name", "group.name.conflict", exception.getMessage());
            prepareForm(model, form, id);
            return "groups/form";
        }
        redirect.addFlashAttribute("message", "Группа обновлена");
        return "redirect:/groups";
    }

    /**
     * Deletes an empty group or reports why deletion is unavailable.
     * @param id identifier of the kindergarten group
     * @param redirect attributes retained for the redirected request
     * @return redirect to the kindergarten group list
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        try {
            service.delete(id);
            redirect.addFlashAttribute("message", "Группа удалена");
        } catch (ConflictException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/groups";
    }

    private void prepareForm(Model model, GroupForm form, Long id) {
        model.addAttribute("groupForm", form);
        model.addAttribute("groupId", id);
    }
}

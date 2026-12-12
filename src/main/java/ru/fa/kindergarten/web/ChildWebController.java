package ru.fa.kindergarten.web;

import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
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
import ru.fa.kindergarten.child.ChildService;
import ru.fa.kindergarten.group.KindergartenGroupService;

/** Server-rendered interface for child search and CRUD operations. */
@Controller
@RequestMapping("/children")
public class ChildWebController {
    private final ChildService childService;
    private final KindergartenGroupService groupService;

    /**
     * Creates the controller with application services.
     * @param childService service for child records
     * @param groupService service for kindergarten groups
     */
    public ChildWebController(ChildService childService, KindergartenGroupService groupService) {
        this.childService = childService;
        this.groupService = groupService;
    }

    /**
     * Displays a searchable, sortable, paginated table.
     * @param query optional substring of the child's name
     * @param page zero-based page number
     * @param sort field to sort by
     * @param direction direction of the requested sort
     * @param model model populated for the template
     * @return template for the child record list
     */
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String query,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "lastName") String sort,
                       @RequestParam(defaultValue = "ASC") Sort.Direction direction,
                       Model model) {
        model.addAttribute("children", childService.findAll(query, page, 20, sort, direction));
        model.addAttribute("query", query);
        model.addAttribute("sort", sort);
        model.addAttribute("direction", direction);
        return "children/list";
    }

    /**
     * Opens an empty creation form.
     * @param model model populated for the template
     * @return template for the new child record form
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        prepareForm(model, new ChildForm(), null);
        return "children/form";
    }

    /**
     * Validates and creates a child.
     * @param form submitted form fields
     * @param result binding and validation results for the form
     * @param model model populated for the template
     * @param redirect attributes retained for the redirected request
     * @return form with validation feedback or redirect to the child record list
     */
    @PostMapping
    public String create(@Valid @ModelAttribute("childForm") ChildForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, form, null);
            return "children/form";
        }
        childService.create(form.toRequest());
        redirect.addFlashAttribute("message", "Воспитанник добавлен");
        return "redirect:/children";
    }

    /**
     * Opens an edit form.
     * @param id identifier of the child record
     * @param model model populated for the template
     * @return template for the prefilled child record form
     */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable long id, Model model) {
        prepareForm(model, ChildForm.from(childService.findById(id)), id);
        return "children/form";
    }

    /**
     * Validates and updates a child.
     * @param id identifier of the child record
     * @param form submitted form fields
     * @param result binding and validation results for the form
     * @param model model populated for the template
     * @param redirect attributes retained for the redirected request
     * @return form with validation feedback or redirect to the child record list
     */
    @PostMapping("/{id}")
    public String update(@PathVariable long id, @Valid @ModelAttribute("childForm") ChildForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            prepareForm(model, form, id);
            return "children/form";
        }
        childService.update(id, form.toRequest());
        redirect.addFlashAttribute("message", "Данные воспитанника обновлены");
        return "redirect:/children";
    }

    /**
     * Deletes a child through a CSRF-protected form.
     * @param id identifier of the child record
     * @param redirect attributes retained for the redirected request
     * @return redirect to the child record list
     */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirect) {
        childService.delete(id);
        redirect.addFlashAttribute("message", "Запись удалена");
        return "redirect:/children";
    }

    private void prepareForm(Model model, ChildForm form, Long id) {
        model.addAttribute("childForm", form);
        model.addAttribute("groups", groupService.findAll());
        model.addAttribute("childId", id);
    }
}

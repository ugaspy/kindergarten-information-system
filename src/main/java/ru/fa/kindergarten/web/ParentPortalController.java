package ru.fa.kindergarten.web;

import java.security.Principal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.kindergarten.child.ChildService;

/** Displays parent records and manages administrator-approved links. */
@Controller
public class ParentPortalController {
    private final JdbcTemplate database;
    private final ChildService children;

    /**
     * Creates the portal controller.
     * @param database connection to the application database
     * @param children service providing choices for the administrator
     */
    public ParentPortalController(JdbcTemplate database, ChildService children) {
        this.database = database;
        this.children = children;
    }

    /**
     * Displays the child associated with the authenticated parent.
     * @param principal authenticated parent
     * @param model view attributes
     * @return parent portal template
     */
    @GetMapping("/parent")
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public String portal(Principal principal, Model model) {
        String login = principal.getName();
        model.addAttribute("children", database.queryForList("""
                select c.first_name, c.last_name, g.name as group_name
                from app_users u join children c on c.id = u.child_id
                left join kindergarten_groups g on g.id = c.group_id
                where lower(u.username) = lower(?) and u.role = 'PARENT' and u.enabled
                """, login));
        model.addAttribute("marks", database.queryForList("""
                select a.attendance_date, a.status from app_users u
                join attendance_records a on a.child_id = u.child_id
                where lower(u.username) = lower(?) and u.role = 'PARENT' and u.enabled
                order by a.attendance_date desc limit 30
                """, login));
        return "parent";
    }

    /**
     * Lists parents and children available for linking.
     * @param model view attributes
     * @return administrator linking template
     */
    @GetMapping("/admin/parent-links")
    public String links(Model model) {
        model.addAttribute("parents", database.queryForList("""
                select id, username, full_name, child_id from app_users
                where role = 'PARENT' order by username
                """));
        model.addAttribute("children", children.findAllForSelection());
        return "admin/parent-links";
    }

    /**
     * Saves or clears the parent-to-child link.
     * @param id parent account identifier
     * @param childId child identifier, or null to clear the link
     * @param redirect flash message target
     * @return redirect to the linking page
     */
    @PostMapping("/admin/parent-links/{id}")
    public String link(@PathVariable long id, @RequestParam(required = false) Long childId,
                       RedirectAttributes redirect) {
        int changed = database.update("""
                update app_users set child_id = ?
                where id = ? and role = 'PARENT'
                  and (cast(? as bigint) is null or exists(select 1 from children where id = ?))
                """, childId, id, childId, childId);
        redirect.addFlashAttribute("message", changed == 1
                ? "Привязка сохранена" : "Родитель или воспитанник не найден");
        return "redirect:/admin/parent-links";
    }
}

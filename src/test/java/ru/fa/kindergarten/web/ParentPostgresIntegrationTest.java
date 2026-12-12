package ru.fa.kindergarten.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;

/** Exercises the parent portal and Flyway schema against a disposable PostgreSQL database. */
@EnabledIfEnvironmentVariable(named = "COURSEWORK_TEST_DB_URL", matches = "jdbc:postgresql:.*/kindergarten_it_[a-z0-9_]+")
@SpringBootTest(properties = {
        "spring.datasource.url=${COURSEWORK_TEST_DB_URL}",
        "spring.datasource.username=${COURSEWORK_TEST_DB_USER:kindergarten}",
        "spring.datasource.password=${COURSEWORK_TEST_DB_PASSWORD:kindergarten}",
        "app.bootstrap-admin-password="
})
@AutoConfigureMockMvc
@Transactional
class ParentPostgresIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;
    private Long parentId;
    private Long otherChild;

    @BeforeEach
    void insertFixture() {
        Long ownChild = insertChild("Анна", "Своёва");
        otherChild = insertChild("Михаил", "Другов");
        parentId = db.queryForObject("""
                insert into app_users (username, email, password_hash, full_name, role, child_id)
                values ('integration.parent', 'integration.parent@example.test', 'unused', 'Тестовый родитель', 'PARENT', ?)
                returning id
                """, Long.class, ownChild);
        db.update("""
                insert into attendance_records(child_id, attendance_date, status)
                values (?, date '2026-10-12', 'PRESENT'), (?, date '2026-10-13', 'SICK')
                """, ownChild, otherChild);
    }

    @Test
    @WithMockUser(username = "integration.parent", roles = "PARENT")
    void parentReadsOnlyLinkedChildAndMarks() throws Exception {
        mvc.perform(get("/parent").param("childId", otherChild.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Своёва Анна")))
                .andExpect(content().string(containsString("2026-10-12")))
                .andExpect(content().string(not(containsString("Другов"))))
                .andExpect(content().string(not(containsString("2026-10-13"))));
    }

    @Test
    @WithMockUser(username = "integration.parent", roles = "PARENT")
    void parentCannotChangeOwnLink() throws Exception {
        mvc.perform(post("/admin/parent-links/{id}", parentId).with(csrf())
                        .param("childId", otherChild.toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanReplaceAndClearLink() throws Exception {
        mvc.perform(post("/admin/parent-links/{id}", parentId)
                        .param("childId", otherChild.toString()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/parent-links/{id}", parentId).with(csrf())
                        .param("childId", otherChild.toString()))
                .andExpect(redirectedUrl("/admin/parent-links"))
                .andExpect(flash().attribute("message", "Привязка сохранена"));
        org.junit.jupiter.api.Assertions.assertEquals(otherChild, selectedChild());
        mvc.perform(post("/admin/parent-links/{id}", parentId).with(csrf()))
                .andExpect(redirectedUrl("/admin/parent-links"))
                .andExpect(flash().attribute("message", "Привязка сохранена"));
        org.junit.jupiter.api.Assertions.assertNull(selectedChild());
    }

    @Test
    @WithMockUser(username = "integration.parent", roles = "PARENT")
    void deletedChildClearsLinkAndRemovesMarks() throws Exception {
        Long childId = selectedChild();
        db.update("delete from children where id = ?", childId);
        org.junit.jupiter.api.Assertions.assertNull(selectedChild());
        org.junit.jupiter.api.Assertions.assertEquals(0L, db.queryForObject(
                "select count(*) from attendance_records where child_id = ?", Long.class, childId));
        mvc.perform(get("/parent")).andExpect(status().isOk())
                .andExpect(content().string(containsString("пока не связана")));
    }

    private Long insertChild(String first, String last) {
        return db.queryForObject("""
                insert into children (first_name, last_name, birth_date, parent_full_name, parent_phone)
                values (?, ?, date '2021-01-01', 'Тестовый родитель', '+70000000000')
                returning id
                """, Long.class, first, last);
    }

    private Long selectedChild() {
        return db.queryForObject("select child_id from app_users where id = ?", Long.class, parentId);
    }
}

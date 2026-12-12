package ru.fa.kindergarten.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.fa.kindergarten.account.UserAccountService;
import ru.fa.kindergarten.account.Role;
import ru.fa.kindergarten.attendance.AttendanceService;
import ru.fa.kindergarten.child.ChildService;
import ru.fa.kindergarten.group.KindergartenGroupService;
import ru.fa.kindergarten.security.SecurityConfig;
import ru.fa.kindergarten.common.ResourceNotFoundException;
import ru.fa.kindergarten.statistics.StatisticsService;
import ru.fa.kindergarten.statistics.StatisticsSummary;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/** MVC and authorization checks for mandatory web pages. */
@WebMvcTest(controllers = {HomeController.class, ChildWebController.class, AuthWebController.class,
        GroupWebController.class, AttendanceWebController.class, StatisticsWebController.class,
        UserAdminWebController.class})
@Import(SecurityConfig.class)
class WebAccessTest {
    @Test
    @WithMockUser(roles = "STAFF")
    void unexpectedFailureShowsSafeErrorPage() throws Exception {
        when(groupService.findAll()).thenThrow(new IllegalStateException("internal-test-detail"));
        mvc.perform(get("/groups").accept(org.springframework.http.MediaType.TEXT_HTML))
                .andExpect(status().isInternalServerError())
                .andExpect(view().name("error/500"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("internal-test-detail"))));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void childWithoutGroupRendersInTable() throws Exception {
        var child = new ru.fa.kindergarten.child.Child("Иван", "Иванов",
                java.time.LocalDate.of(2020, 1, 1), "Анна Иванова", "+79990000000", null);
        org.springframework.test.util.ReflectionTestUtils.setField(child, "id", 1L);
        when(childService.findAll(anyString(), anyInt(), anyInt(), anyString(), any()))
                .thenReturn(new PageImpl<>(List.of(child)));
        mvc.perform(get("/children"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("Не назначена")));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void invalidDateShowsBadRequestPage() throws Exception {
        mvc.perform(get("/attendance").param("from", "invalid-date"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error/400"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void missingChildShowsNotFoundPage() throws Exception {
        when(childService.findById(99L)).thenThrow(new ResourceNotFoundException("Ребенок не найден"));
        mvc.perform(get("/children/99/edit"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));
    }

    @Autowired MockMvc mvc;
    @MockitoBean ChildService childService;
    @MockitoBean KindergartenGroupService groupService;
    @MockitoBean UserAccountService userAccountService;
    @MockitoBean AttendanceService attendanceService;
    @MockitoBean StatisticsService statisticsService;

    @Test
    void guestIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/children"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void parentCannotOpenStaffTable() throws Exception {
        mvc.perform(get("/children")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCanOpenChildTable() throws Exception {
        when(childService.findAll(anyString(), anyInt(), anyInt(), anyString(), any()))
                .thenReturn(new PageImpl<>(List.of()));
        mvc.perform(get("/children"))
                .andExpect(status().isOk())
                .andExpect(view().name("children/list"));
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void authenticatedUserCanOpenAboutPage() throws Exception {
        mvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(view().name("about"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void csrfProtectsDeleteForm() throws Exception {
        mvc.perform(post("/children/1/delete"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/children/1/delete").with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    void guestCanOpenRegistrationForm() throws Exception {
        mvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    void invalidRegistrationReturnsForm() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("username", "x")
                        .param("email", "incorrect")
                        .param("fullName", "")
                        .param("password", "weak"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCanOpenGroupTable() throws Exception {
        when(groupService.findAll()).thenReturn(List.of());
        mvc.perform(get("/groups"))
                .andExpect(status().isOk())
                .andExpect(view().name("groups/list"));
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void parentCannotOpenGroupTable() throws Exception {
        mvc.perform(get("/groups")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void invalidGroupReturnsForm() throws Exception {
        mvc.perform(post("/groups").with(csrf())
                        .param("name", "")
                        .param("minimumAge", "7")
                        .param("maximumAge", "2")
                        .param("capacity", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("groups/form"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCanOpenAttendanceJournal() throws Exception {
        when(attendanceService.findForPeriod(any(), any())).thenReturn(List.of());
        mvc.perform(get("/attendance"))
                .andExpect(status().isOk())
                .andExpect(view().name("attendance/list"));
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void parentCannotOpenAttendanceJournal() throws Exception {
        mvc.perform(get("/attendance")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void invalidAttendanceReturnsForm() throws Exception {
        when(childService.findAllForSelection()).thenReturn(List.of());
        mvc.perform(post("/attendance").with(csrf())
                        .param("childId", "0")
                        .param("date", "2099-01-01")
                        .param("status", "PRESENT"))
                .andExpect(status().isOk())
                .andExpect(view().name("attendance/form"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCanOpenStatistics() throws Exception {
        when(statisticsService.calculate(any(), any())).thenReturn(new StatisticsSummary(
                0, 0, 0, 0, 0, 0.0,
                java.time.LocalDate.of(2026, 12, 1), java.time.LocalDate.of(2026, 12, 11)));
        mvc.perform(get("/statistics"))
                .andExpect(status().isOk())
                .andExpect(view().name("statistics"));
    }

    @Test
    @WithMockUser(roles = "PARENT")
    void parentCannotOpenStatistics() throws Exception {
        mvc.perform(get("/statistics")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void administratorCanOpenUserManagement() throws Exception {
        when(userAccountService.findAll()).thenReturn(List.of());
        mvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users"));
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotOpenUserManagement() throws Exception {
        mvc.perform(get("/admin/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void administratorCanChangeRoleWithCsrf() throws Exception {
        mvc.perform(post("/admin/users/7/role").with(csrf()).param("role", "STAFF"))
                .andExpect(status().is3xxRedirection());
        verify(userAccountService).changeRole(7L, Role.STAFF);
    }
}

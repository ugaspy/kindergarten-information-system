package ru.fa.kindergarten.account;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.fa.kindergarten.common.ConflictException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Unit tests for registration and account administration rules. */
@ExtendWith(MockitoExtension.class)
class UserAccountServiceTest {
    @Mock UserAccountRepository repository;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserAccountService service;

    @Test
    void registerAlwaysCreatesParentAndHashesPassword() {
        RegistrationRequest request = new RegistrationRequest(
                "ivan", "IVAN@example.com", "StrongPass1", "Нечаев Иван Михайлович");
        when(repository.existsByUsernameIgnoreCase("ivan")).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("ivan@example.com")).thenReturn(false);
        when(encoder.encode("StrongPass1")).thenReturn("bcrypt-hash");
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        UserSummary result = service.registerParent(request);

        assertEquals(Role.PARENT, result.role());
        assertEquals("ivan@example.com", result.email());
        verify(encoder).encode("StrongPass1");
    }

    @Test
    void rejectDuplicateUsernameBeforeHashing() {
        RegistrationRequest request = new RegistrationRequest(
                "ivan", "ivan@example.com", "StrongPass1", "Иван Нечаев");
        when(repository.existsByUsernameIgnoreCase("ivan")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.registerParent(request));
        verify(encoder, never()).encode(any());
        verify(repository, never()).save(any());
    }

    @Test
    void rejectDuplicateEmail() {
        RegistrationRequest request = new RegistrationRequest(
                "ivan", "ivan@example.com", "StrongPass1", "Иван Нечаев");
        when(repository.existsByUsernameIgnoreCase("ivan")).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("ivan@example.com")).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.registerParent(request));
        verify(repository, never()).save(any());
    }

    @Test
    void protectLastAdministratorFromDemotion() {
        UserAccount admin = new UserAccount("admin", "admin@example.com", "hash", "Администратор", Role.ADMIN);
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.findByRoleAndEnabledTrueOrderById(Role.ADMIN)).thenReturn(List.of(admin));

        assertThrows(ConflictException.class, () -> service.changeRole(1L, Role.STAFF));
        assertEquals(Role.ADMIN, admin.getRole());
    }

    @Test
    void protectLastAdministratorFromDisabling() {
        UserAccount admin = new UserAccount("admin", "admin@example.com", "hash", "Администратор", Role.ADMIN);
        when(repository.findById(1L)).thenReturn(Optional.of(admin));
        when(repository.findByRoleAndEnabledTrueOrderById(Role.ADMIN)).thenReturn(List.of(admin));

        assertThrows(ConflictException.class, () -> service.changeEnabled(1L, false));
        assertTrue(admin.isEnabled());
    }

    @Test
    void disabledAdministratorCanBeDemotedWhileLastActiveAdminRemains() {
        UserAccount active = new UserAccount("active", "active@example.com", "hash", "Администратор", Role.ADMIN);
        UserAccount disabled = new UserAccount("disabled", "disabled@example.com", "hash", "Отключённый", Role.ADMIN);
        disabled.changeEnabled(false);
        when(repository.findByRoleAndEnabledTrueOrderById(Role.ADMIN)).thenReturn(List.of(active));
        when(repository.findById(2L)).thenReturn(Optional.of(disabled));

        assertEquals(Role.STAFF, service.changeRole(2L, Role.STAFF).role());
        assertTrue(active.isEnabled());
    }

    @Test
    void oneOfTwoActiveAdministratorsCanBeDisabled() {
        UserAccount first = new UserAccount("first", "first@example.com", "hash", "Первый", Role.ADMIN);
        UserAccount second = new UserAccount("second", "second@example.com", "hash", "Второй", Role.ADMIN);
        when(repository.findByRoleAndEnabledTrueOrderById(Role.ADMIN)).thenReturn(List.of(first, second));
        when(repository.findById(1L)).thenReturn(Optional.of(first));

        org.junit.jupiter.api.Assertions.assertFalse(service.changeEnabled(1L, false).enabled());
        assertTrue(second.isEnabled());
    }
}

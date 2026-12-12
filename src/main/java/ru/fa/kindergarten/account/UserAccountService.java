package ru.fa.kindergarten.account;

import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.kindergarten.common.ConflictException;
import ru.fa.kindergarten.common.ResourceNotFoundException;

import java.util.List;
import java.util.Locale;

/** Account registration, administration, and authentication lookup service. */
@Service
@Transactional(readOnly = true)
public class UserAccountService implements UserDetailsService {
    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates the account service.
     * @param repository account persistence and administrator locks
     * @param passwordEncoder encoder for new account passwords
     */
    public UserAccountService(UserAccountRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers an account with the parent role and stores a hash of the password.
     * @param request validated registration details
     * @return account summary without credentials
     * @throws ConflictException if the login or email is already registered
     */
    @Transactional
    public UserSummary registerParent(RegistrationRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Пользователь с таким логином уже существует");
        }
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Пользователь с такой электронной почтой уже существует");
        }
        UserAccount account = new UserAccount(username, email, passwordEncoder.encode(request.password()),
                request.fullName().trim(), Role.PARENT);
        return UserSummary.from(repository.save(account));
    }

    /**
     * Lists accounts for the administration screen.
     * @return account summaries sorted by login
     */
    public List<UserSummary> findAll() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "username")).stream()
                .map(UserSummary::from)
                .toList();
    }

    /**
     * Changes the role and preserves at least one active administrator.
     * @param id account identifier
     * @param role new role
     * @return updated account summary
     * @throws ConflictException if this removes the last active administrator
     * @throws ResourceNotFoundException if the account does not exist
     */
    @Transactional
    public UserSummary changeRole(long id, Role role) {
        int activeAdmins = repository.findByRoleAndEnabledTrueOrderById(Role.ADMIN).size();
        UserAccount account = requireAccount(id);
        if (account.getRole() == Role.ADMIN && account.isEnabled() && role != Role.ADMIN && activeAdmins <= 1) {
            throw new ConflictException("Нельзя изменить роль последнего активного администратора");
        }
        account.changeRole(role);
        return UserSummary.from(account);
    }

    /**
     * Changes whether the account can sign in.
     * @param id account identifier
     * @param enabled whether login is permitted
     * @return updated account summary
     * @throws ConflictException if this disables the last active administrator
     * @throws ResourceNotFoundException if the account does not exist
     */
    @Transactional
    public UserSummary changeEnabled(long id, boolean enabled) {
        int activeAdmins = repository.findByRoleAndEnabledTrueOrderById(Role.ADMIN).size();
        UserAccount account = requireAccount(id);
        if (account.getRole() == Role.ADMIN && account.isEnabled() && !enabled && activeAdmins <= 1) {
            throw new ConflictException("Нельзя отключить последнего активного администратора");
        }
        account.changeEnabled(enabled);
        return UserSummary.from(account);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    private UserAccount requireAccount(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }
}

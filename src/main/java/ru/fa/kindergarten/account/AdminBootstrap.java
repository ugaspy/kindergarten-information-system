package ru.fa.kindergarten.account;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates the first administrator only when an environment password is explicitly supplied. */
@Component
public class AdminBootstrap implements ApplicationRunner {
    private final UserAccountRepository repository;
    private final PasswordEncoder encoder;
    private final String password;

    /**
     * Creates the bootstrap component.
     * @param repository account repository
     * @param encoder password encoder
     * @param password plaintext password supplied for hashing
     */
    public AdminBootstrap(UserAccountRepository repository, PasswordEncoder encoder,
                          @Value("${app.bootstrap-admin-password:}") String password) {
        this.repository = repository;
        this.encoder = encoder;
        this.password = password;
    }

    /** Creates a single administrator without embedding a default password in source code. */
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (password.isBlank() || repository.countByRole(Role.ADMIN) > 0) {
            return;
        }
        repository.save(new UserAccount("admin", "admin@localhost", encoder.encode(password),
                "Администратор", Role.ADMIN));
    }
}

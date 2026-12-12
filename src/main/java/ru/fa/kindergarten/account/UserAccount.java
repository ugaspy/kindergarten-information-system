package ru.fa.kindergarten.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/** Persistent application account used by Spring Security. */
@Entity
@Table(name = "app_users")
public class UserAccount implements UserDetails {
    /** Identifier of the account. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Account login. */
    @Column(nullable = false, length = 60)
    private String username;

    /** Account email address. */
    @Column(nullable = false, length = 160)
    private String email;

    /** Encoded password used for authentication. */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    /** Account holder's display name. */
    @Column(name = "full_name", nullable = false, length = 160)
    private String fullName;

    /** Application role. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /** Whether the account can sign in. */
    @Column(nullable = false)
    private boolean enabled = true;

    /** Creates an empty instance for JPA. */
    protected UserAccount() {}

    /**
     * Creates a persistent account with an already encoded password.
     * @param username account login
     * @param email account email address
     * @param passwordHash encoded password used for authentication
     * @param fullName account holder's display name
     * @param role application role
     */
    public UserAccount(String username, String email, String passwordHash, String fullName, Role role) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
    }

    /**
     * Changes the role after service-layer authorization checks.
     * @param role application role
     */
    public void changeRole(Role role) {
        this.role = role;
    }

    /**
     * Enables or disables authentication for the account.
     * @param enabled whether the account can sign in
     */
    public void changeEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** {@return identifier of the account} */
    public Long getId() { return id; }
    /** {@return account email address} */
    public String getEmail() { return email; }
    /** {@return account holder's display name} */
    public String getFullName() { return fullName; }
    /** {@return application role} */
    public Role getRole() { return role; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return username; }

    @Override
    public boolean isEnabled() { return enabled; }
}

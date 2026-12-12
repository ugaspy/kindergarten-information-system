package ru.fa.kindergarten.account;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

/** Persistence operations for application accounts. */
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    /**
     * Looks up an account by login, ignoring case.
     * @param username login entered by the user
     * @return matching account, if present
     */
    Optional<UserAccount> findByUsernameIgnoreCase(String username);
    /**
     * Checks whether a login has already been registered.
     * @param username proposed login
     * @return whether the login exists, ignoring case
     */
    boolean existsByUsernameIgnoreCase(String username);
    /**
     * Checks whether an email address has already been registered.
     * @param email proposed address
     * @return whether the address exists, ignoring case
     */
    boolean existsByEmailIgnoreCase(String email);
    /**
     * Counts all accounts with the specified role, including disabled accounts.
     * @param role account role
     * @return number of matching accounts
     */
    long countByRole(Role role);

    /**
     * Locks active accounts of the given role in identifier order.
     * @param role role whose active accounts are locked
     * @return active accounts held until the enclosing transaction completes
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    List<UserAccount> findByRoleAndEnabledTrueOrderById(Role role);
}

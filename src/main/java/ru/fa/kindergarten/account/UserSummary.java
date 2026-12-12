package ru.fa.kindergarten.account;

/**
 * Safe account representation that never exposes the password hash.
 * @param id identifier of the account
 * @param username account login
 * @param email account email address
 * @param fullName account holder's display name
 * @param role application role
 * @param enabled whether the account can sign in
 */
public record UserSummary(Long id, String username, String email, String fullName, Role role, boolean enabled) {
    /**
     * Builds a safe representation from a persistent account.
     * @param account account entity to summarize
     * @return account summary for the response
     */
    public static UserSummary from(UserAccount account) {
        return new UserSummary(account.getId(), account.getUsername(), account.getEmail(),
                account.getFullName(), account.getRole(), account.isEnabled());
    }
}

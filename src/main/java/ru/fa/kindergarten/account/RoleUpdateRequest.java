package ru.fa.kindergarten.account;

import jakarta.validation.constraints.NotNull;

/**
 * Administrator request for changing an account role.
 * @param role application role
 */
public record RoleUpdateRequest(@NotNull Role role) {}

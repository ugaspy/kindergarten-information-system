package ru.fa.kindergarten.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Public registration data. The role is intentionally not accepted from the client.
 * @param username account login
 * @param email account email address
 * @param password plaintext password supplied for hashing
 * @param fullName account holder's display name
 */
public record RegistrationRequest(
        @NotBlank @Size(min = 3, max = 60)
        @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Логин содержит недопустимые символы")
        String username,
        @NotBlank @Email @Size(max = 160) String email,
        @NotBlank @Size(min = 10, max = 72)
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
                message = "Пароль должен содержать строчную, прописную букву и цифру")
        String password,
        @NotBlank @Size(max = 160) String fullName) {}

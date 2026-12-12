package ru.fa.kindergarten.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Security policy backed by persistent application accounts. */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /** Creates the application security configuration. */
    public SecurityConfig() {}
    /** Configures URL authorization, form login, CSRF, and logout. */
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/login", "/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers("/api/children/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/api/groups/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/api/attendance/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/children/**", "/groups/**", "/attendance/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/statistics/**").hasAnyRole("ADMIN", "STAFF")
                        .requestMatchers("/parent", "/parent/**").hasRole("PARENT")
                        .requestMatchers("/api/admin/**", "/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .formLogin(login -> login.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"))
                .build();
    }

    /** Password hashing algorithm used by application accounts. */
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
}


package ru.fa.kindergarten;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point of the kindergarten information system. */
@SpringBootApplication
public class KindergartenApplication {
    /** Creates the Spring Boot application configuration. */
    public KindergartenApplication() {}

    /**
     * Starts the Spring application context.
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(KindergartenApplication.class, args);
    }
}


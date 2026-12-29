package com.minibank.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the mini banking backend. It scans all modules of the project (package {@code com.minibank}).
 */
@SpringBootApplication(scanBasePackages = "com.minibank")
public class MiniBankingApplication {

    /**
     * Starts the application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(MiniBankingApplication.class, args);
    }
}

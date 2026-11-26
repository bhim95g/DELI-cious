package com.pluralsight;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the DELI-cious web API on http://localhost:8080 */
@SpringBootApplication
public class DeliciousApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeliciousApplication.class, args);
    }
}

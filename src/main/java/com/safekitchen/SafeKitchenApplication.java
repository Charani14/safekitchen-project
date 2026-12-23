package com.safekitchen;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Main class: starts the Spring Boot application
@SpringBootApplication
public class SafeKitchenApplication {

    // Program starts here
    public static void main(String[] args) {
        // Start the web server and load everything
        SpringApplication.run(SafeKitchenApplication.class, args);
    }
}

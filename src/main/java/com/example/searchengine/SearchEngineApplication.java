package com.example.searchengine;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Spring Boot application.
 *
 * @SpringBootApplication enables:
 * 1. Auto-configuration (sets up Tomcat web server, JSON serialization, JPA, H2)
 * 2. Component scanning (discovers @RestController, @Service, @Repository in this package)
 */
@SpringBootApplication
public class SearchEngineApplication {

    public static void main(String[] args) {
        SpringApplication.run(SearchEngineApplication.class, args);
    }
}

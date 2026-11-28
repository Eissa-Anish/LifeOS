package com.lifeos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for LifeOS.
 * Database auto-configurations are excluded via application.properties for Stage 1.
 */
@SpringBootApplication
public class LifeosApplication {

    public static void main(String[] args) {
        SpringApplication.run(LifeosApplication.class, args);
    }
}

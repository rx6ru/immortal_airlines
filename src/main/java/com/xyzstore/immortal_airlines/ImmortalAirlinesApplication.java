package com.xyzstore.immortal_airlines;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * LEARNING POINT: The Bootstrap Class
 * * This class is the single entry point for our entire backend application.
 * * @SpringBootApplication: This tells Spring Boot to start scanning this package
 * and all sub-packages for components (@Controller, @Service, @Repository, etc.)
 * and automatically configure necessary services based on the dependencies in pom.xml.
 */

@SpringBootApplication
@EnableJpaAuditing
public class ImmortalAirlinesApplication {

    public static void main(String[] args) {
        // Launches the Spring application context, which manages all components (beans).
        SpringApplication.run(ImmortalAirlinesApplication.class, args);
    }

}

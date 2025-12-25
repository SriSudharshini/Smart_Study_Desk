package com.studydesk.smart_study_desk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SmartStudyDeskApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartStudyDeskApplication.class, args);
        System.out.println("\n===========================================");
        System.out.println("Smart Study Desk Application Started!");
        System.out.println("Access the application at: http://localhost:8080");
        System.out.println("H2 Console: http://localhost:8080/h2-console");
        System.out.println("===========================================\n");
    }
}
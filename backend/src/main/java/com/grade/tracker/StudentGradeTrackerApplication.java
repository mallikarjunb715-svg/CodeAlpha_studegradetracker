package com.grade.tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StudentGradeTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentGradeTrackerApplication.class, args);
        System.out.println("==================================================================");
        System.out.println(" Student Grade Tracker Spring Boot REST API is running on:       ");
        System.out.println(" http://localhost:8080/api/students                              ");
        System.out.println(" http://localhost:8080/api/analytics                             ");
        System.out.println("==================================================================");
    }
}

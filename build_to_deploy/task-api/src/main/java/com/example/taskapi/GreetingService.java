package com.example.taskapi;

import org.springframework.stereotype.Service;

@Service
public class GreetingService {
    public String greet() {
        return "Hello from Spring Boot!";
    }
}
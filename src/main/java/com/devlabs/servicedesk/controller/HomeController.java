package com.devlabs.servicedesk.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/api/health")
    public String checkHealth() {

        return "Service Desk Application is running!";

    }
}

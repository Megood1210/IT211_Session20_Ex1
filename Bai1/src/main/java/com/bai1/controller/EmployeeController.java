package com.bai1.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    @GetMapping
    public String getEmployees() {
        return "Protected Employee Data";
    }
}
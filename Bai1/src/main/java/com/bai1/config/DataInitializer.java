package com.bai1.config;

import com.bai1.entity.Employee;
import com.bai1.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner init(EmployeeRepository employeeRepository) {
        return args -> {
            if (employeeRepository.findByUsername("admin").isEmpty()) {
                Employee employee = Employee.builder().username("admin").password(passwordEncoder
                                .encode("123456"))
                        .enabled(true).build();

                employeeRepository.save(employee);

                System.out.println("Admin account created!");
            }
        };
    }
}
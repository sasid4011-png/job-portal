package com.capstone.jobportal.config;

import com.capstone.jobportal.domain.Role;
import com.capstone.jobportal.dto.*;
import com.capstone.jobportal.repository.UserRepository;
import com.capstone.jobportal.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "app.seed", havingValue = "true")
public class DemoData {

    @Bean
    CommandLineRunner seed(UserRepository users, AuthService auth, JobService jobs) {
        return args -> {
            if (users.count() > 0) {
                return;
            }
            auth.register(new RegisterRequest("Asha Rao", "employer@demo.com", "Demo@1234",
                    Role.EMPLOYER, "Nimbus Labs"));
            auth.register(new RegisterRequest("Ravi Kumar", "candidate@demo.com", "Demo@1234",
                    Role.CANDIDATE, null));
            Long employerId = users.findByEmail("employer@demo.com").orElseThrow().getId();
            jobs.create(employerId, new JobRequest("Java Backend Developer",
                    "Build REST APIs with Spring Boot and PostgreSQL.", "Bengaluru", 900000));
            jobs.create(employerId, new JobRequest("QA Engineer",
                    "Write automated tests for web services.", "Pune", 650000));
            jobs.create(employerId, new JobRequest("DevOps Intern",
                    "Help maintain CI pipelines and Docker builds.", "Remote", 240000));
        };
    }
}

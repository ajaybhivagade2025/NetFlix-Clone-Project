package com.netflix.demo;

import com.netflix.demo.entity.User;
import com.netflix.demo.enums.Role;
import com.netflix.demo.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);

        System.out.println("This is main class" +
                "Start the first");
	}

    @Bean
    CommandLineRunner initAdmin(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (!repo.existsByRole(Role.ADMIN)) {
                User admin = new User();
                admin.setFullName("Admin Boss");
                admin.setEmail("admin@company.com");
                admin.setPassword(encoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setActive(true);
                admin.setEmailVerified(true);
                repo.save(admin);
            }
        };

    }

}

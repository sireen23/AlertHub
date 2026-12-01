package com.mst.config;

import com.mst.model.User;
import com.mst.repo.RoleRepo;
import com.mst.repo.UserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;

@Configuration
public class UserDataInitializerConfig {
    @Bean
    @Order(2)
    public CommandLineRunner initAdmin(
            UserRepo userRepo,
            RoleRepo roleRepo,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_BOOTSTRAP_PASSWORD:}") String bootstrapPassword,
            @Value("${ADMIN_BOOTSTRAP_EMAIL:}") String bootstrapEmail) {
        return args -> {
            User admin = userRepo.findByUsername("admin").orElseGet(() -> {
                User user = new User();
                user.setUsername("admin");
                user.setEmail(bootstrapEmail.isBlank() ? "admin@example.invalid" : bootstrapEmail);
                return user;
            });

            if (!"admin".equals(admin.getUsername())) {
                throw new IllegalStateException("The username admin is reserved for the bootstrap account");
            }
            if (admin.getPassword() == null || !admin.getPassword().startsWith("$2")) {
                if (bootstrapPassword.isBlank() || bootstrapPassword.length() < 16
                        || bootstrapPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
                    throw new IllegalStateException(
                            "Set ADMIN_BOOTSTRAP_PASSWORD to at least 16 characters and at most 72 UTF-8 bytes");
                }
                admin.setPassword(passwordEncoder.encode(bootstrapPassword));
            }

            admin.setRoles(new HashSet<>(roleRepo.findAllByOrderById()));
            userRepo.save(admin);

            userRepo.findAll().forEach(user -> {
                if (user.getPassword() != null && !user.getPassword().startsWith("$2")) {
                    user.setPassword(passwordEncoder.encode(user.getPassword()));
                    userRepo.save(user);
                }
            });
        };
    }
}

package com.securebank.config;

import com.securebank.user.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(UserRepository userRepository,
                      RoleRepository roleRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${ADMIN_EMAIL:admin@securebank.local}") String adminEmail,
                      @Value("${ADMIN_PASSWORD:Admin123!}") String adminPassword) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }
        Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
        userRepository.save(new AppUser(
                adminEmail,
                passwordEncoder.encode(adminPassword),
                "SecureBank",
                "Admin",
                null,
                adminRole
        ));
    }
}

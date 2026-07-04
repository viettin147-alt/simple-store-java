package com.example.simplestore.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.user.User;
import com.example.simplestore.user.UserRepository;
import com.example.simplestore.user.RoleRepository;

@Component
@Order(10)
public class AdminUserInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminUserInitializer.class);

    static final String ADMIN_EMAIL = "admin@simplestore.local";
    static final String ADMIN_PASSWORD = "Admin123!";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserInitializer(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.existsByEmailIgnoreCase(ADMIN_EMAIL)) {
            return;
        }

        var adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN is not configured."));
        var userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new IllegalStateException("ROLE_USER is not configured."));

        User admin = new User();
        admin.setEmail(ADMIN_EMAIL);
        admin.setFullName("Store Administrator");
        admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
        admin.setEnabled(true);
        admin.setAccountLocked(false);
        admin.getRoles().add(adminRole);
        admin.getRoles().add(userRole);

        userRepository.save(admin);
        log.info("Created default administrator account {}", ADMIN_EMAIL);
    }
}

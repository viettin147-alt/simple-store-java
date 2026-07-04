package com.example.simplestore.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.simplestore.user.Role;
import com.example.simplestore.user.RoleRepository;

@Component
@Order(0)
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        ensureRole("ROLE_USER");
        ensureRole("ROLE_ADMIN");
    }

    private void ensureRole(String name) {
        if (roleRepository.findByName(name).isPresent()) {
            return;
        }

        Role role = new Role();
        role.setName(name);
        roleRepository.save(role);
    }
}

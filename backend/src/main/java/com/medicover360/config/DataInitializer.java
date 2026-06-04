package com.medicover360.config;

import com.medicover360.domain.Role;
import com.medicover360.domain.RoleName;
import com.medicover360.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        for (RoleName value : RoleName.values()) {
            roleRepository.findByName(value).orElseGet(() -> {
                Role role = new Role();
                role.setName(value);
                return roleRepository.save(role);
            });
        }
    }
}


package com.medicover360.config;

import com.medicover360.domain.Role;
import com.medicover360.domain.RoleName;
import com.medicover360.domain.User;
import com.medicover360.repository.RoleRepository;
import com.medicover360.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile("!prod")
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> {
                Role r = new Role();
                r.setName(rn);
                return roleRepository.save(r);
            });
        }

        // Ensure a local super admin exists for dev/test
        String superEmail = "superadmin@medicover365.com";
        userRepository.findByEmail(superEmail).orElseGet(() -> {
            User u = new User();
            u.setFirstName("Super");
            u.setLastName("Admin");
            u.setEmail(superEmail);
            u.setPassword(passwordEncoder.encode("ChangeMe@123"));
            u.setPhone("0000000000");
            u.setApproved(true);
            u.setActive(true);
            Role superRole = roleRepository.findByName(RoleName.SUPER_ADMIN).orElse(null);
            u.setRole(superRole);
            return userRepository.save(u);
        });
    }
}

package com.university.sfis.config;

import com.university.sfis.common.enums.RoleName;
import com.university.sfis.common.enums.UserStatus;
import com.university.sfis.user.account.entity.Role;
import com.university.sfis.user.account.entity.User;
import com.university.sfis.user.account.repository.RoleRepository;
import com.university.sfis.user.account.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bootstraps the roles and the first administrator account. Flyway owns the schema; this only
 * inserts data that needs the application's password encoder.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-email:admin@sfis.local}")
    private String adminEmail;

    @Value("${app.seed.admin-password:Admin@12345}")
    private String adminPassword;

    @Value("${app.seed.admin-name:System Administrator}")
    private String adminName;

    @Override
    @Transactional
    public void run(String... args) {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByName(roleName)
                    .orElseGet(() -> roleRepository.save(newRole(roleName)));
        }

        userRepository.findByEmailIgnoreCase(adminEmail).orElseGet(() -> {
            Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                    .orElseThrow(() -> new IllegalStateException("ADMIN role was not created"));
            User user = new User();
            user.setEmail(adminEmail.toLowerCase());
            user.setPassword(passwordEncoder.encode(adminPassword));
            user.setFullName(adminName);
            user.setRole(adminRole);
            user.setStatus(UserStatus.ACTIVE);
            log.info("Created seed administrator account: {}", adminEmail);
            return userRepository.save(user);
        });
    }

    private Role newRole(RoleName roleName) {
        Role role = new Role();
        role.setName(roleName);
        return role;
    }
}

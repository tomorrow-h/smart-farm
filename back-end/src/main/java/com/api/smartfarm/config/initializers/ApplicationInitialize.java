package com.api.smartfarm.config.initializers;

import com.api.smartfarm.common.constants.Constant;
import com.api.smartfarm.entities.Role;
import com.api.smartfarm.entities.User;
import com.api.smartfarm.enums.RoleType;
import com.api.smartfarm.repositories.RoleRepository;
import com.api.smartfarm.repositories.UserRepository;
import com.api.smartfarm.services.PasswordService;

import com.api.smartfarm.services.RoleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApplicationInitialize implements CommandLineRunner {
    private static final String ADMIN_USERNAME = "admin";

    @Value("${app.admin.password}")
    private String adminPassword;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RoleService roleService;
    private final PasswordService passwordService;

    private void initializeRole(RoleType roleType, LocalDateTime now) {
        roleRepository.findByName(roleType)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleType);
                    role.setCreatedAt(now);
                    role.setUpdatedAt(now);

                    log.info("Creating role: {}", roleType);

                    return roleRepository.save(role);
                });
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            LocalDateTime now = LocalDateTime.now(
                    ZoneId.of(Constant.TIMEZONE_VIETNAM)
            );

            initializeRole(RoleType.ADMIN, now);
            initializeRole(RoleType.FARMER, now);
            initializeRole(RoleType.IOT, now);

            if (userRepository.existsByUsername(ADMIN_USERNAME))
                return;
            if (userRepository.existsByRole_Name(RoleType.ADMIN))
                return;

            Role adminRole = roleService.getByType(RoleType.ADMIN).orElse(null);
            User admin = new User();
            admin.setUsername(ADMIN_USERNAME);
            admin.setPassword(passwordService.encryptPassword(adminPassword));

            admin.setActive(true);
            admin.setRole(adminRole);

            admin.setCreatedAt(now);
            admin.setUpdatedAt(now);

            userRepository.save(admin);
            log.info("Default admin account created successfully.");
        } catch (Exception e) {
            log.error("Failed to create default admin account", e);
        }
    }
}

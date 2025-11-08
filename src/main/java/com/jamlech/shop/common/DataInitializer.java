package com.jamlech.shop.common;

import com.jamlech.shop.AuthModule.permission.Permission;
import com.jamlech.shop.AuthModule.permission.PermissionRepository;
import com.jamlech.shop.AuthModule.role.Role;
import com.jamlech.shop.AuthModule.role.RoleRepository;
import com.jamlech.shop.AuthModule.user.User;
import com.jamlech.shop.AuthModule.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Starting data initialization...");

        // 1️⃣ Create default permissions (using Set)
        createPermissionsIfNotExist(Set.of(
                "USER_READ", "USER_CREATE", "USER_UPDATE", "USER_DELETE",
                "PRODUCT_READ", "PRODUCT_CREATE", "PRODUCT_UPDATE", "PRODUCT_DELETE"
        ));

        Set<Role> roles = createRolesIfNotExist(Set.of(
                Role.builder()
                        .roleName("ROLE_ADMIN")
                        .description("Full access to all operations")
                        .permissions(new HashSet<>(permissionRepository.findAll()))
                        .build(),
                Role.builder()
                        .roleName("ROLE_USER")
                        .description("Basic user access")
                        .permissions(
                                permissionRepository.findAll().stream()
                                        .filter(p -> p.getPermissionName().startsWith("PRODUCT_READ"))
                                        .collect(Collectors.toSet())
                        )
                        .build()
        ));
        createDefaultAdminUser(roles);
        log.info("✅ Data initialization complete.");
    }

    // 3️⃣ Create default admin user
    private void createDefaultAdminUser(Set<Role> availableRoles) {
        final String adminEmail = "admin@shop.com";
        final String adminPassword = "Admin@123";

        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            log.info("Admin user already exists: {}", adminEmail);
            return;
        }

        // Find the admin role
        Role adminRole = availableRoles.stream()
                .filter(role -> "ROLE_ADMIN".equalsIgnoreCase(role.getRoleName()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("ROLE_ADMIN role not found — cannot create admin user"));

        User adminUser = User.builder()
                .firstName("System")
                .lastName("Administrator")
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .phoneNumber("0712345678")
                .dateOfBirth(LocalDate.of(1990, 1, 1))
                .enabled(true)
                .accountLocked(false)
                .credentialsExpired(false)
                .emailVerified(true)
                .phoneVerified(true)
                .roles(Set.of(adminRole))
                .build();

        userRepository.save(adminUser);
        log.info("Default admin user created successfully: {} / {}", adminEmail, adminPassword);
    }

    private Set<Role> createRolesIfNotExist(Set<Role> rolesToCreate) {
        Set<Role> createdOrExistingRoles = new HashSet<>();

        for (Role role : rolesToCreate) {
            Role existingRole = roleRepository.findByRoleName(role.getRoleName())
                    .orElseGet(() -> {
                        Role newRole = Role.builder()
                                .roleName(role.getRoleName())
                                .description(role.getDescription())
                                .permissions(role.getPermissions())
                                .build();
                        Role savedRole = roleRepository.save(newRole);
                        log.info("Created role: {}", role.getRoleName());
                        return savedRole;
                    });

            createdOrExistingRoles.add(existingRole);
        }

        return createdOrExistingRoles;
    }


    private void createPermissionsIfNotExist(Set<String> names) {
        names.forEach(name -> {
            if (!permissionRepository.existsByPermissionName(name)) {
                permissionRepository.save(
                        Permission.builder()
                                .permissionName(name)
                                .description("Permission for " + name)
                                .build()
                );
                log.info("Created permission: {}", name);
            }
        });
    }

}

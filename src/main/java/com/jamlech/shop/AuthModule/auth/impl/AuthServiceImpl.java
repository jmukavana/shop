package com.jamlech.shop.AuthModule.auth.impl;

import com.jamlech.shop.AuthModule.auth.AuthService;
import com.jamlech.shop.AuthModule.auth.mapper.AuthMapper;
import com.jamlech.shop.AuthModule.auth.request.AuthRequest;
import com.jamlech.shop.AuthModule.auth.request.RefreshRequest;
import com.jamlech.shop.AuthModule.auth.request.RegisterRequest;
import com.jamlech.shop.AuthModule.auth.response.AuthResponse;
import com.jamlech.shop.AuthModule.role.RoleRepository;
import com.jamlech.shop.AuthModule.security.JwtService;
import com.jamlech.shop.AuthModule.user.User;
import com.jamlech.shop.AuthModule.role.Role;
import com.jamlech.shop.AuthModule.user.UserRepository;
import com.jamlech.shop.AuthModule.user.mapper.UserMapper;
import com.jamlech.shop.Exceptions.BusinessException;
import com.jamlech.shop.customer.Customer;
import com.jamlech.shop.customer.CustomerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static com.jamlech.shop.Exceptions.ErrorCode.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private  final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private  final AuthMapper authMapper;
    private final PasswordEncoder passwordEncoder;
    private final CustomerRepository customerRepository;

    @Override
    public AuthResponse login(AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        User user = (User) authentication.getPrincipal();
        String accessToken = this.jwtService.generateAccessToken(user.getUsername());
        String refreshToken=this.jwtService.generateRefreshToken(user.getUsername());

        // Upsert customer record and update last login date
        this.customerRepository.findByEmailIgnoreCase(user.getEmail())
                .ifPresentOrElse(existing -> {
                    existing.setLastLoginDate(LocalDateTime.now());
                    customerRepository.save(existing);
                }, () -> {
                    Customer customer = Customer.builder()
                            .firstName(user.getFirstName())
                            .lastName(user.getLastName())
                            .email(user.getEmail())
                            .phoneNumber(user.getPhoneNumber())
                            .dateOfBirth(user.getDateOfBirth())
                            .emailVerified(user.isEmailVerified())
                            .phoneVerified(user.isPhoneVerified())
                            .lastLoginDate(LocalDateTime.now())
                            .build();
                    customerRepository.save(customer);
                });

        String tokenType = "Bearer";

        return  AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType(tokenType)
                .build();
    }

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        checkUserEmail(request.getEmail());
        checkUserPhoneNumber(request.getPhoneNumber());
        checkPasswords(request.getPassword(), request.getConfirmPassword());

        Role userRole = this.roleRepository.findByRoleName("ROLE_USER")
                .orElseThrow(() -> new EntityNotFoundException("Role user does not exist"));
        Set<Role> roles = new HashSet<>();
        roles.add(userRole);

        User user = this.userMapper.toUser(request);
        user.setRoles(roles);
        log.debug("Saving user {}", user);
        this.userRepository.save(user);

        Set<User> users = new HashSet<>();
        users.add(user);
        userRole.setUsers(users);

        this.roleRepository.save(userRole);

        // Create corresponding Customer record upon registration
        if (!this.customerRepository.existsByEmailIgnoreCase(user.getEmail())) {
            Customer customer = Customer.builder()
                    .firstName(user.getFirstName())
                    .lastName(user.getLastName())
                    .email(user.getEmail())
                    .phoneNumber(user.getPhoneNumber())
                    .dateOfBirth(user.getDateOfBirth())
                    .emailVerified(user.isEmailVerified())
                    .phoneVerified(user.isPhoneVerified())
                    .build();
            this.customerRepository.save(customer);
        }

    }

    @Override
    public AuthResponse refresh(RefreshRequest request) {
        final String newAccessToken = this.jwtService.refreshAccessToken(request.getRefreshToken());
        final String tokenType = "Bearer";
        return this.authMapper.toAuthResponse(newAccessToken, request.getRefreshToken(), tokenType);
    }

    private void checkUserEmail(final String email) {
        final boolean emailExists = this.userRepository.existsByEmailIgnoreCase(email);
        if (emailExists) {
            throw new BusinessException(EMAIL_ALREADY_EXISTS);
        }
    }

    private void checkPasswords(final String password,
                                final String confirmPassword) {
        if (password == null || !password.equals(confirmPassword)) {
            throw new BusinessException(PASSWORD_MISMATCH);
        }
    }

    private void checkUserPhoneNumber(final String phoneNumber) {
        final boolean phoneNumberExists = this.userRepository.existsByPhoneNumber(phoneNumber);
        if (phoneNumberExists) {
            throw new BusinessException(PHONE_ALREADY_EXISTS);
        }
    }



}

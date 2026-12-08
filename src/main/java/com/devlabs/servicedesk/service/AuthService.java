package com.devlabs.servicedesk.service;

import com.devlabs.servicedesk.dto.SignupRequest;
import com.devlabs.servicedesk.dto.SignupResponse;
import com.devlabs.servicedesk.entity.Role;
import com.devlabs.servicedesk.entity.UserAccount;
import com.devlabs.servicedesk.repository.UserAccountRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.devlabs.servicedesk.dto.LoginRequest;
import com.devlabs.servicedesk.dto.LoginResponse;
@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserAccountRepository userAccountRepository,
                       PasswordEncoder passwordEncoder) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public SignupResponse signup(SignupRequest request) {

        String username = request.getUsername().trim();

        if (userAccountRepository.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        UserAccount user = new UserAccount();

        user.setUsername(username);
        user.setDisplayName(request.getDisplayName().trim());

        // Encrypt the password before storing it
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Public signup always creates an EMPLOYEE
        user.setRole(Role.EMPLOYEE);
        user.setEnabled(true);

        UserAccount savedUser = userAccountRepository.save(user);

        return new SignupResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getDisplayName(),
                savedUser.getRole().name()
        );
    }

    public LoginResponse login(LoginRequest request) {

        // Step 1: Find user by username
        UserAccount user = userAccountRepository
                .findByUsername(request.getUsername().trim())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Invalid username or password"
                        )
                );

        // Step 2: Check whether account is enabled
        if (!user.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "User account is disabled"
            );
        }

        // Step 3: Verify password
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        }

        // Step 4: Return login response
        return new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole().name(),
                "Login successful"
        );
    }
}
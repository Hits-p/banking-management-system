package com.portfolio.banking.service;

import com.portfolio.banking.dto.auth.AuthResponse;
import com.portfolio.banking.dto.auth.LoginRequest;
import com.portfolio.banking.dto.auth.RegisterRequest;
import com.portfolio.banking.entity.User;
import com.portfolio.banking.entity.enums.Role;
import com.portfolio.banking.exception.BadRequestException;
import com.portfolio.banking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email is already registered");
        }

        User user = User.builder()
                .fullName(request.fullName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.password()))
                .role(Role.CUSTOMER)
                .build();
        User savedUser = userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        return toAuthResponse(savedUser, jwtService.generateToken(userDetails));
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.password())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("User account not found"));
        UserDetails userDetails = userDetailsService.loadUserByUsername(normalizedEmail);
        return toAuthResponse(user, jwtService.generateToken(userDetails));
    }

    private AuthResponse toAuthResponse(User user, String token) {
        return new AuthResponse("Bearer", token, user.getId(), user.getFullName(), user.getEmail());
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}

package com.buildora.backend.auth.service;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildora.backend.auth.dto.LoginRequest;
import com.buildora.backend.auth.dto.LoginResponse;
import com.buildora.backend.auth.dto.RegisterRequest;
import com.buildora.backend.common.exception.ConflictException;
import com.buildora.backend.common.exception.UnauthorizedException;
import com.buildora.backend.user.dto.UserResponse;
import com.buildora.backend.user.entity.User;
import com.buildora.backend.user.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Bu e-posta adresi zaten kayıtlı.");
        }

        User user = new User(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password()));
        try {
            return UserResponse.from(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Bu e-posta adresi zaten kayıtlı.");
        }
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(() -> new UnauthorizedException("E-posta veya parola hatalı."));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("E-posta veya parola hatalı.");
        }
        return jwtService.createToken(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

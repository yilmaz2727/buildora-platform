package com.buildora.backend.user.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildora.backend.common.exception.UnauthorizedException;
import com.buildora.backend.user.dto.UserResponse;
import com.buildora.backend.user.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse findByAuthenticatedUser(String subject) {
        try {
            Long userId = Long.valueOf(subject);
            return userRepository.findById(userId)
                    .map(UserResponse::from)
                    .orElseThrow(() -> new UnauthorizedException("Kullanıcı bulunamadı."));
        } catch (NumberFormatException exception) {
            throw new UnauthorizedException("Geçersiz kullanıcı kimliği.");
        }
    }
}

package com.example.authservice.service;


import com.example.authservice.constants.Constants;
import com.example.authservice.entity.RefreshTokenDocument;
import com.example.authservice.exception.CustomException;
import com.example.authservice.repo.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenDocument createRefreshToken(String userId) {

        RefreshTokenDocument refreshToken = RefreshTokenDocument.builder()
                .id(UUID.randomUUID().toString())
                .token(UUID.randomUUID().toString())
                .userId(userId)
                .expiryDate(LocalDateTime.now().plusSeconds(Constants.REFRESH_TOKEN_EXPIRATION / 1000))
                .createdAt(LocalDateTime.now())
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshTokenDocument verifyExpiration(RefreshTokenDocument token) {

        if (token.isExpired()) {
            refreshTokenRepository.delete(token);
            throw CustomException.unauthorized("Refresh token expired. Please login again");
        }

        return token;
    }

    public RefreshTokenDocument findByToken(String token) {

        return refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> CustomException.notFound("Invalid refresh token"));
    }

    public void deleteByUserId(String userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

    public void deleteByToken(String token) {

        RefreshTokenDocument refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> CustomException.notFound("Invalid refresh token"));

        refreshTokenRepository.delete(refreshToken);
    }
}
package com.example.authservice.service;

import com.example.authservice.constants.Constants;
import com.example.authservice.dto.request.LoginRequest;
import com.example.authservice.dto.request.RefreshTokenRequest;
import com.example.authservice.dto.request.RegisterRequest;
import com.example.authservice.dto.request.ResetPasswordRequest;
import com.example.authservice.dto.resp.AuthResponse;
import com.example.authservice.entity.PasswordResetTokenDocument;
import com.example.authservice.entity.RefreshTokenDocument;
import com.example.authservice.entity.UserDocument;
import com.example.authservice.entity.VerificationTokenDocument;
import com.example.authservice.exception.CustomException;
import com.example.authservice.repo.PasswordResetTokenRepository;
import com.example.authservice.repo.UserRepository;
import com.example.authservice.repo.VerificationTokenRepository;
import com.example.authservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UserDetailsService userDetailsService;
    @Autowired
    private VerificationTokenRepository verificationTokenRepository;
    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

//    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw CustomException.conflict(Constants.USER_ALREADY_EXISTS);
        }

        Set<String> roles = new HashSet<>();
        roles.add(Constants.ROLE_ADMIN);

        UserDocument user = UserDocument.builder()
                .id(UUID.randomUUID().toString())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .roles(roles)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        UserDocument savedUser = userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String accessToken = jwtService.generateToken(userDetails);
        RefreshTokenDocument refreshToken = tokenService.createRefreshToken(savedUser.getId());

        return buildAuthResponse(savedUser, accessToken, refreshToken.getToken());
    }

    //@Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        UserDocument user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> CustomException.notFound(Constants.USER_NOT_FOUND));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String accessToken = jwtService.generateToken(userDetails);

        tokenService.deleteByUserId(user.getId());
        RefreshTokenDocument refreshToken = tokenService.createRefreshToken(user.getId());

        return buildAuthResponse(user, accessToken, refreshToken.getToken());
    }

    //@Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshTokenDocument refreshToken = tokenService.findByToken(request.getRefreshToken());
        tokenService.verifyExpiration(refreshToken);

        UserDocument user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> CustomException.notFound(Constants.USER_NOT_FOUND));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String newAccessToken = jwtService.generateToken(userDetails);

        return buildAuthResponse(user, newAccessToken, refreshToken.getToken());
    }

    private AuthResponse buildAuthResponse(UserDocument user, String accessToken, String refreshToken) {
        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(Constants.JWT_EXPIRATION / 1000)
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .roles(user.getRoles())
                .build();
    }
    public void logout(String refreshToken) {

        RefreshTokenDocument token = tokenService.findByToken(refreshToken);

        tokenService.deleteByToken(token.getToken());
    }
    public void verifyEmail(String token) {

        VerificationTokenDocument verificationToken = verificationTokenRepository
                .findByToken(token)
                .orElseThrow(() -> CustomException.notFound("Invalid verification token"));

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw CustomException.badRequest("Verification token expired");
        }

        UserDocument user = userRepository.findById(verificationToken.getUserId())
                .orElseThrow(() -> CustomException.notFound(Constants.USER_NOT_FOUND));

        user.setEnabled(true);
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        verificationTokenRepository.delete(verificationToken);
    }
    public void sendPasswordReset(String email) {

        UserDocument user = userRepository.findByEmail(email)
                .orElseThrow(() -> CustomException.notFound(Constants.USER_NOT_FOUND));

        String token = UUID.randomUUID().toString();

        PasswordResetTokenDocument resetToken = PasswordResetTokenDocument.builder()
                .id(UUID.randomUUID().toString())
                .token(token)
                .userId(user.getId())
                .expiryDate(LocalDateTime.now().plusHours(1))
                .build();

        passwordResetTokenRepository.save(resetToken);

        // In production use EmailService
        System.out.println("Password reset link: http://localhost:8080/reset-password?token=" + token);
    }
    public void resetPassword(ResetPasswordRequest request) {

        PasswordResetTokenDocument tokenDoc = passwordResetTokenRepository
                .findByToken(request.getToken())
                .orElseThrow(() -> CustomException.notFound("Invalid reset token"));

        if (tokenDoc.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw CustomException.badRequest("Reset token expired");
        }

        UserDocument user = userRepository.findById(tokenDoc.getUserId())
                .orElseThrow(() -> CustomException.notFound(Constants.USER_NOT_FOUND));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);

        passwordResetTokenRepository.delete(tokenDoc);
    }
}
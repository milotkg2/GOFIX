package com.gofix.service;

import com.gofix.dto.AuthResponse;
import com.gofix.dto.ForgotPasswordRequest;
import com.gofix.dto.LoginRequest;
import com.gofix.dto.MessageResponse;
import com.gofix.dto.RegisterRequest;
import com.gofix.dto.ResetPasswordRequest;
import com.gofix.dto.UserResponse;
import com.gofix.exception.BadRequestException;
import com.gofix.exception.ConflictException;
import com.gofix.exception.UnauthorizedException;
import com.gofix.model.PasswordResetToken;
import com.gofix.model.User;
import com.gofix.model.enums.Role;
import com.gofix.repository.PasswordResetTokenRepository;
import com.gofix.repository.UserRepository;
import com.gofix.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final long RESET_TOKEN_TTL_HOURS = 1;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MailService mailService;
    private final String frontendBaseUrl;

    public AuthService(
            UserRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            MailService mailService,
            @Value("${gofix.frontend.base-url}") String frontendBaseUrl
    ) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mailService = mailService;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email().toLowerCase())) {
            throw new ConflictException("El correo electrónico ya está registrado. Inicia sesión o usa otro correo.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setPhone(request.phone().trim());
        user.setRole(Role.CLIENTE);
        user.setActive(true);

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser.getEmail(), savedUser.getId(), savedUser.getRole().name());

        return new AuthResponse(token, UserResponse.from(savedUser));
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().toLowerCase().trim())
                .orElseThrow(() -> new UnauthorizedException("Credenciales incorrectas"));

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException("Credenciales incorrectas");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getId(), user.getRole().name());
        return new AuthResponse(token, UserResponse.from(user));
    }

    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email().toLowerCase().trim()).ifPresent(user -> {
            String tokenValue = UUID.randomUUID().toString();

            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setToken(tokenValue);
            resetToken.setUser(user);
            resetToken.setExpiresAt(LocalDateTime.now().plusHours(RESET_TOKEN_TTL_HOURS));
            passwordResetTokenRepository.save(resetToken);

            String resetLink = frontendBaseUrl + "/auth/reset-password?token=" + tokenValue;
            mailService.sendPasswordResetEmail(user.getEmail(), resetLink);
            log.info("Enlace de recuperación generado para {}: {}", user.getEmail(), resetLink);
        });

        return new MessageResponse(
                "Si el correo está registrado, recibirás un enlace para restablecer tu contraseña."
        );
    }

    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new BadRequestException("El enlace de recuperación no es válido"));

        if (resetToken.isUsed()) {
            throw new BadRequestException("El enlace de recuperación ya fue utilizado");
        }

        if (resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("El enlace de recuperación ha expirado");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        resetToken.setUsed(true);

        userRepository.save(user);
        passwordResetTokenRepository.save(resetToken);

        return new MessageResponse("Contraseña actualizada correctamente. Ya puedes iniciar sesión.");
    }
}

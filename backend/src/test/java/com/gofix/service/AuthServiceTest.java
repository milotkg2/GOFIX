package com.gofix.service;

import com.gofix.dto.LoginRequest;
import com.gofix.dto.RegisterRequest;
import com.gofix.dto.ResetPasswordRequest;
import com.gofix.exception.BadRequestException;
import com.gofix.exception.ConflictException;
import com.gofix.exception.UnauthorizedException;
import com.gofix.model.PasswordResetToken;
import com.gofix.model.User;
import com.gofix.model.enums.Role;
import com.gofix.repository.PasswordResetTokenRepository;
import com.gofix.repository.UserRepository;
import com.gofix.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private MailService mailService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                passwordResetTokenRepository,
                passwordEncoder,
                jwtService,
                mailService,
                "http://localhost:4200"
        );
    }

    @Test
    void registerShouldCreateClientUser() {
        RegisterRequest request = new RegisterRequest(
                "Juan Pérez",
                "juan@test.cl",
                "Password1",
                "+56912345678"
        );

        when(userRepository.existsByEmail("juan@test.cl")).thenReturn(false);
        when(passwordEncoder.encode("Password1")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });
        when(jwtService.generateToken("juan@test.cl", 1L, Role.CLIENTE.name())).thenReturn("jwt-token");

        var response = authService.register(request);

        assertEquals("jwt-token", response.token());
        assertEquals(Role.CLIENTE, response.user().role());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerShouldFailWhenEmailExists() {
        RegisterRequest request = new RegisterRequest(
                "Juan Pérez",
                "juan@test.cl",
                "Password1",
                "+56912345678"
        );

        when(userRepository.existsByEmail("juan@test.cl")).thenReturn(true);

        assertThrows(ConflictException.class, () -> authService.register(request));
    }

    @Test
    void loginShouldReturnTokenForValidCredentials() {
        User user = buildUser();
        when(userRepository.findByEmail("juan@test.cl")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password1", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken("juan@test.cl", 1L, Role.CLIENTE.name())).thenReturn("jwt-token");

        var response = authService.login(new LoginRequest("juan@test.cl", "Password1"));

        assertEquals("jwt-token", response.token());
        assertEquals("juan@test.cl", response.user().email());
    }

    @Test
    void loginShouldFailForInvalidCredentials() {
        when(userRepository.findByEmail("juan@test.cl")).thenReturn(Optional.empty());

        assertThrows(UnauthorizedException.class,
                () -> authService.login(new LoginRequest("juan@test.cl", "Password1")));
    }

    @Test
    void resetPasswordShouldUpdatePasswordWhenTokenIsValid() {
        User user = buildUser();
        PasswordResetToken token = new PasswordResetToken();
        token.setToken("valid-token");
        token.setUser(user);
        token.setExpiresAt(LocalDateTime.now().plusMinutes(30));
        token.setUsed(false);

        when(passwordResetTokenRepository.findByToken("valid-token")).thenReturn(Optional.of(token));
        when(passwordEncoder.encode("NewPassword1")).thenReturn("new-encoded-password");

        var response = authService.resetPassword(new ResetPasswordRequest("valid-token", "NewPassword1"));

        assertEquals("Contraseña actualizada correctamente. Ya puedes iniciar sesión.", response.message());
        verify(userRepository).save(user);
    }

    @Test
    void resetPasswordShouldFailWhenTokenExpired() {
        PasswordResetToken token = new PasswordResetToken();
        token.setToken("expired-token");
        token.setUser(buildUser());
        token.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        token.setUsed(false);

        when(passwordResetTokenRepository.findByToken("expired-token")).thenReturn(Optional.of(token));

        assertThrows(BadRequestException.class,
                () -> authService.resetPassword(new ResetPasswordRequest("expired-token", "NewPassword1")));
    }

    @Test
    void forgotPasswordShouldNotRevealIfEmailExists() {
        when(userRepository.findByEmail("unknown@test.cl")).thenReturn(Optional.empty());

        var response = authService.forgotPassword(new com.gofix.dto.ForgotPasswordRequest("unknown@test.cl"));

        assertNotNull(response.message());
        verify(mailService, never()).sendPasswordResetEmail(anyString(), anyString());
    }

    @Test
    void forgotPasswordShouldGenerateTokenWhenEmailExists() {
        User user = buildUser();
        when(userRepository.findByEmail("juan@test.cl")).thenReturn(Optional.of(user));

        authService.forgotPassword(new com.gofix.dto.ForgotPasswordRequest("juan@test.cl"));

        ArgumentCaptor<PasswordResetToken> captor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(passwordResetTokenRepository).save(captor.capture());
        verify(mailService).sendPasswordResetEmail(anyString(), anyString());
        assertNotNull(captor.getValue().getToken());
    }

    private User buildUser() {
        User user = new User();
        user.setId(1L);
        user.setFullName("Juan Pérez");
        user.setEmail("juan@test.cl");
        user.setPassword("encoded-password");
        user.setPhone("+56912345678");
        user.setRole(Role.CLIENTE);
        user.setActive(true);
        return user;
    }
}

package com.gofix.service;

import com.gofix.dto.LoginRequest;
import com.gofix.dto.RegisterRequest;
import com.gofix.exception.ConflictException;
import com.gofix.exception.UnauthorizedException;
import com.gofix.model.User;
import com.gofix.model.enums.Role;
import com.gofix.repository.UserRepository;
import com.gofix.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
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

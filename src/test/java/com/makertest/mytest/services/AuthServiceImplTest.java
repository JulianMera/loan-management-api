package com.makertest.mytest.services;

import com.makertest.mytest.dto.AuthResponseDTO;
import com.makertest.mytest.dto.LoginRequestDTO;
import com.makertest.mytest.dto.RegisterRequestDTO;
import com.makertest.mytest.exceptions.DuplicateResourceException;
import com.makertest.mytest.exceptions.UnauthorizedException;
import com.makertest.mytest.models.User;
import com.makertest.mytest.models.enums.Role;
import com.makertest.mytest.repositories.UserRepository;
import com.makertest.mytest.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_shouldCreateUserWithUserRoleAndReturnToken() {
        RegisterRequestDTO request = new RegisterRequestDTO("user@test.com", "secret123");
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });
        when(jwtService.generateToken(any(User.class))).thenReturn("jwt-token");

        AuthResponseDTO response = authService.register(request);

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.email()).isEqualTo("user@test.com");
        assertThat(response.role()).isEqualTo(Role.USER);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getPassword()).isEqualTo("encoded-password");
    }

    @Test
    void register_shouldThrowWhenEmailAlreadyExists() {
        RegisterRequestDTO request = new RegisterRequestDTO("user@test.com", "secret123");
        when(userRepository.findByEmail("user@test.com"))
                .thenReturn(Optional.of(User.builder().id(1L).email("user@test.com").build()));

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("user@test.com");

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldReturnTokenWhenCredentialsAreValid() {
        LoginRequestDTO request = new LoginRequestDTO("user@test.com", "secret123");
        User user = User.builder()
                .id(1L)
                .email("user@test.com")
                .password("encoded-password")
                .role(Role.USER)
                .build();

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        AuthResponseDTO response = authService.login(request);

        assertThat(response.token()).isEqualTo("jwt-token");
        assertThat(response.email()).isEqualTo("user@test.com");
        assertThat(response.role()).isEqualTo(Role.USER);
    }

    @Test
    void login_shouldThrowWhenUserDoesNotExist() {
        LoginRequestDTO request = new LoginRequestDTO("unknown@test.com", "secret123");
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Credenciales inválidas");
    }

    @Test
    void login_shouldThrowWhenPasswordIsIncorrect() {
        LoginRequestDTO request = new LoginRequestDTO("user@test.com", "wrong-password");
        User user = User.builder()
                .id(1L)
                .email("user@test.com")
                .password("encoded-password")
                .role(Role.USER)
                .build();

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded-password")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Credenciales inválidas");
    }
}

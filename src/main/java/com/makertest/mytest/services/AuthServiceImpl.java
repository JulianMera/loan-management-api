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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new DuplicateResourceException("Ya existe un usuario con el email: " + request.email());
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(user);
        return buildAuthResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException("Credenciales inválidas");
        }

        return buildAuthResponse(user);
    }

    private AuthResponseDTO buildAuthResponse(User user) {
        return new AuthResponseDTO(jwtService.generateToken(user), user.getEmail(), user.getRole());
    }
}

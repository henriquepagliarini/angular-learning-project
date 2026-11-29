package com.angular_learning_project.backend.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.angular_learning_project.backend.dto.request.AuthRequestDTO;
import com.angular_learning_project.backend.dto.request.RegisterRequestDTO;
import com.angular_learning_project.backend.dto.response.AuthResult;
import com.angular_learning_project.backend.dto.response.UserResponseDTO;
import com.angular_learning_project.backend.exception.EmailAlreadyExistsException;
import com.angular_learning_project.backend.exception.InvalidCredentialsException;
import com.angular_learning_project.backend.model.User;
import com.angular_learning_project.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResult register(RegisterRequestDTO request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Este email já está em uso.");
        }

        User newUser = new User();
        newUser.setEmail(request.email());
        newUser.setPassword(passwordEncoder.encode(request.password()));
        newUser.setNickname(generateDefaultNickname(request.email()));
        User savedUser = userRepository.save(newUser);
        UserResponseDTO userDto = userService.mapToResponseDTO(savedUser);
        String token = jwtService.generateToken(savedUser);
        return new AuthResult(userDto, token);
    }

    public AuthResult login(AuthRequestDTO request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Email incorreto."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException("Senha incorreta.");
        }

        UserResponseDTO userDto = userService.mapToResponseDTO(user);
        String token = jwtService.generateToken(user);
        return new AuthResult(userDto, token);
    }

    private String generateDefaultNickname(String email) {
        String prefix = email.split("@")[0];
        return prefix.length() > 30 ? prefix.substring(0, 30) : prefix;
    }
}

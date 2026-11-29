package com.angular_learning_project.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.angular_learning_project.backend.dto.request.AuthRequestDTO;
import com.angular_learning_project.backend.dto.request.RegisterRequestDTO;
import com.angular_learning_project.backend.dto.response.AuthResponseDTO;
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

    @Transactional
    public AuthResponseDTO register(RegisterRequestDTO request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException("Este email já está em uso.");
        }

        User newUser = new User();
        newUser.setEmail(request.email());
        newUser.setPassword(request.password());

        User savedUser = userRepository.save(newUser);
        UserResponseDTO userDto = userService.mapToResponseDTO(savedUser);
        return new AuthResponseDTO(userDto);
    }

    public AuthResponseDTO login(AuthRequestDTO request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Email incorreto."));

        if (!user.getPassword().equals(request.password())) {
            throw new InvalidCredentialsException("Senha incorreta.");
        }

        UserResponseDTO userDto = userService.mapToResponseDTO(user);
        return new AuthResponseDTO(userDto);
    }
}

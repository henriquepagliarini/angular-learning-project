package com.angular_learning_project.backend.service;

import org.springframework.stereotype.Service;

import com.angular_learning_project.backend.dto.request.AuthRequestDTO;
import com.angular_learning_project.backend.dto.response.AuthResponseDTO;
import com.angular_learning_project.backend.dto.response.UserResponseDTO;
import com.angular_learning_project.backend.exception.InvalidCredentialsException;
import com.angular_learning_project.backend.model.User;
import com.angular_learning_project.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final UserService userService;

    public AuthResponseDTO login(AuthRequestDTO request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Email incorreto."));

        if (!user.getPassword().equals(request.password())) {
            throw new InvalidCredentialsException("Senha incorreta.");
        }

        UserResponseDTO userDTO = userService.mapToResponseDTO(user);
        return new AuthResponseDTO(userDTO);
    }
}

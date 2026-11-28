package com.angular_learning_project.backend.controller;

import org.springframework.web.bind.annotation.RestController;

import com.angular_learning_project.backend.dto.request.AuthRequestDTO;
import com.angular_learning_project.backend.dto.response.UserResponseDTO;
import com.angular_learning_project.backend.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @PostMapping("/auth")
    public ResponseEntity<UserResponseDTO> auth(@Valid @RequestBody AuthRequestDTO dto) {
        UserResponseDTO response = userService.auth(dto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

}

package com.angular_learning_project.backend.controller;

import org.springframework.web.bind.annotation.RestController;

import com.angular_learning_project.backend.dto.request.AddressRequestDTO;
import com.angular_learning_project.backend.dto.response.AddressResponseDTO;
import com.angular_learning_project.backend.model.User;
import com.angular_learning_project.backend.service.AddressService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @GetMapping
    public ResponseEntity<List<AddressResponseDTO>> findAll(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(addressService.findAllByUser(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> findById(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(addressService.findById(id, user));
    }

    @PostMapping
    public ResponseEntity<AddressResponseDTO> create(@Valid @RequestBody AddressRequestDTO request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(addressService.create(request, user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody AddressRequestDTO request, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(addressService.update(id, request, user));
    }

    @PatchMapping("/{id}/default")
    public ResponseEntity<AddressResponseDTO> setAsDefault(@PathVariable Long id, @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(addressService.setAsDefault(id, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        addressService.delete(id, user);
        return ResponseEntity.noContent().build();
    }
}

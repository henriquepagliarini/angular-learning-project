package com.angular_learning_project.backend.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.angular_learning_project.backend.model.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserIdOrderByIsDefaultDescIdAsc(Long userId);

    long countByUserId(Long userId);

    Optional<Address> findByIdAndUserId(Long id, Long userId);
}

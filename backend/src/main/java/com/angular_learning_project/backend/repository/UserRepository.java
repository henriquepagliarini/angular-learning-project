package com.angular_learning_project.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.angular_learning_project.backend.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    List<User> findAllByOrderByIdAsc();

}

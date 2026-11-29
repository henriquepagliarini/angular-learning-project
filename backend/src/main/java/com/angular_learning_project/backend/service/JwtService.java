package com.angular_learning_project.backend.service;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.angular_learning_project.backend.config.JwtProperties;
import com.angular_learning_project.backend.model.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties jwtProperties;

    public String generateToken(User user) {
        Algorithm algorithm = Algorithm.HMAC256(jwtProperties.secret());

        return JWT.create()
                .withIssuer("angular-learning-project")
                .withSubject(user.getEmail())
                .withIssuedAt(Instant.now())
                .withExpiresAt(Instant.now().plusMillis(jwtProperties.expiration()))
                .sign(algorithm);
    }

    public String validateTokenAndGetSubject(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(jwtProperties.secret());

            return JWT.require(algorithm)
                    .withIssuer("angular-learning-project")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException ex) {
            return null;
        }
    }
}

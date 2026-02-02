package com.microservice.auth_service.repository;

import com.microservice.auth_service.model.AuthUser;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface AuthUserRepository
        extends MongoRepository<AuthUser, String> {

    Optional<AuthUser> findByUsername(String username);
}

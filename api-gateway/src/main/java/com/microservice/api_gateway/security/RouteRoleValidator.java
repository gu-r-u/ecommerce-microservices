package com.microservice.api_gateway.security;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class RouteRoleValidator {

    private static final Map<String, List<String>> ROLE_ACCESS = new HashMap<>();

    static {
        ROLE_ACCESS.put("USER", List.of(
                "/users"
        ));

        ROLE_ACCESS.put("ADMIN", List.of(
                "/users",
                "/users/delete"
        ));
    }

    public boolean isAllowed(String role, String path) {

        List<String> allowedPaths = ROLE_ACCESS.get(role);

        if (allowedPaths == null) return false;

        return allowedPaths.stream()
                .anyMatch(path::startsWith);
    }
}


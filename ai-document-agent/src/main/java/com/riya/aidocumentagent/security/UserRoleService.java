package com.riya.aidocumentagent.security;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class UserRoleService {

    private final Map<String, List<String>> userRoles = Map.of(
            "admin1", List.of("ADMIN"),
            "support1", List.of("SUPPORT")
    );

    public List<String> getRolesForUser(String userId) {
        return userRoles.getOrDefault(userId, List.of());
    }
}
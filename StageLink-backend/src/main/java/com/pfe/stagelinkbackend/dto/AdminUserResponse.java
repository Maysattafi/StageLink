package com.pfe.stagelinkbackend.dto;

public record AdminUserResponse(
        Long id,
        String name,
        String email,
        String role,
        boolean enabled
) {}
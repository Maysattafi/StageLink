package com.pfe.stagelinkbackend.dto;

public record AuthenticatedUser(
        Long id,
        String email,
        String role
) {}
package com.pfe.stagelinkbackend.controller;

import com.pfe.stagelinkbackend.dto.AdminUserResponse;
import com.pfe.stagelinkbackend.service.AdminUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminUserService adminUserService;

    public AdminController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    // Get all users
    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminUserService.getAllUsers());
    }

    // Activate or deactivate a user
    @PatchMapping("/users/{role}/{id}/status")
    public ResponseEntity<Void> updateUserStatus(
            @PathVariable String role,
            @PathVariable Long id,
            @RequestParam boolean enabled) {

        adminUserService.updateUserStatus(id, role, enabled);
        return ResponseEntity.noContent().build();
    }

    // Delete a user
    @DeleteMapping("/users/{role}/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable String role,
            @PathVariable Long id) {

        adminUserService.deleteUser(id, role);
        return ResponseEntity.noContent().build();
    }
}
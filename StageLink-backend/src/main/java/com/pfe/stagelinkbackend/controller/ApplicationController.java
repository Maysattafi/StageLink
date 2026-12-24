
package com.pfe.stagelinkbackend.controller;

import com.pfe.stagelinkbackend.dto.ApplicationRequest;
import com.pfe.stagelinkbackend.dto.ApplicationResponse;
import com.pfe.stagelinkbackend.dto.AuthenticatedUser;
import com.pfe.stagelinkbackend.service.ApplicationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "http://localhost:4200")
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(
            ApplicationService applicationService
    ) {
        this.applicationService = applicationService;
    }

    // GET: All applications (ADMIN)
    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getAllApplications(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                applicationService.getAllApplications(user)
        );
    }

    // GET: One application by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getApplicationById(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                applicationService.getApplicationById(id, user)
        );
    }

    // GET: Applications belonging to the logged-in student
    @GetMapping("/my")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                applicationService.getMyApplications(user)
        );
    }

    // GET: Applications received by the logged-in company
    @GetMapping("/company")
    public ResponseEntity<List<ApplicationResponse>> getCompanyApplications(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                applicationService.getCompanyApplications(user)
        );
    }

    // POST: Student submits an application
    @PostMapping
    public ResponseEntity<ApplicationResponse> createApplication(
            @Valid @RequestBody ApplicationRequest request,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        ApplicationResponse created =
                applicationService.createApplication(request, user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }

    // PUT: Company accepts or rejects an application
    @PutMapping("/{id}/status")
    public ResponseEntity<ApplicationResponse> updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(
                        id,
                        status,
                        user
                )
        );
    }
}


package com.pfe.stagelinkbackend.controller;

import com.pfe.stagelinkbackend.dto.AuthenticatedUser;
import com.pfe.stagelinkbackend.dto.OfferRequest;
import com.pfe.stagelinkbackend.dto.OfferResponse;
import com.pfe.stagelinkbackend.service.OfferService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
@CrossOrigin(origins = "http://localhost:4200")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }
    @GetMapping("/my")
    public List<OfferResponse> getMyOffers(
            @AuthenticationPrincipal AuthenticatedUser user) {

        return offerService.getMyOffers(user);
    }
    // GET: Retrieve all published offers
    @GetMapping
    public Page<OfferResponse> getAllOffers(
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return offerService.getAllOffers(pageable);
    }

    // GET: Retrieve one offer
    @GetMapping("/{id}")
    public ResponseEntity<OfferResponse> getOfferById(
            @PathVariable Long id) {
        return ResponseEntity.ok(offerService.getOfferById(id));
    }

    // GET: Search offers with filters and pagination
    @GetMapping("/search")
    public ResponseEntity<Page<OfferResponse>> searchOffers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @PageableDefault(
                    size = 10,
                    sort = "id",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return ResponseEntity.ok(
                offerService.searchOffers(
                        keyword, location, category, type, pageable));
    }

    // POST: Publish a new offer
    @PostMapping
    public ResponseEntity<OfferResponse> createOffer(
            @Valid @RequestBody OfferRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {

        OfferResponse response = offerService.createOffer(request, user);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PUT: Update an offer
    @PutMapping("/{id}")
    public ResponseEntity<OfferResponse> updateOffer(
            @PathVariable Long id,
            @Valid @RequestBody OfferRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {

        return ResponseEntity.ok(
                offerService.updateOffer(id, request, user));
    }

    // DELETE: Delete an offer
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOffer(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthenticatedUser user) {

        offerService.deleteOffer(id, user);

        return ResponseEntity.noContent().build();
    }
}

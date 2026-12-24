
package com.pfe.stagelinkbackend.service;
import com.pfe.stagelinkbackend.repository.ApplicationRepository;
import com.pfe.stagelinkbackend.dto.AuthenticatedUser;
import com.pfe.stagelinkbackend.dto.OfferRequest;
import com.pfe.stagelinkbackend.dto.OfferResponse;
import com.pfe.stagelinkbackend.entity.Company;
import com.pfe.stagelinkbackend.entity.Offer;
import com.pfe.stagelinkbackend.repository.CompanyRepository;
import com.pfe.stagelinkbackend.repository.OfferRepository;
import com.pfe.stagelinkbackend.repository.OfferSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
@Transactional
public class OfferService {

    private final OfferRepository offerRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationRepository applicationRepository;

    public OfferService(
            OfferRepository offerRepository,
            CompanyRepository companyRepository,
            ApplicationRepository applicationRepository) {

        this.offerRepository = offerRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<OfferResponse> getMyOffers(AuthenticatedUser user) {

        if (user == null || !"COMPANY".equals(user.role())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only companies can view their own offers"
            );
        }

        return offerRepository
                .findByCompanyOwner_Id(user.id())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Convert an Offer entity into an OfferResponse DTO

    private OfferResponse mapToResponse(Offer offer) {
        String companyName = offer.getCompanyOwner().getName();

        return new OfferResponse(
                offer.getId(),
                offer.getTitle(),
                offer.getDescription(),
                companyName,
                offer.getLocation(),
                offer.getCategory(),
                offer.getDuration(),
                offer.getType(),
                offer.getStatus()
        );
    }

    // Get all published offers
    public Page<OfferResponse> getAllOffers(Pageable pageable) {

        Page<Offer> offers = offerRepository.findByStatus(
                "PUBLISHED",
                pageable
        );

        return offers.map(this::mapToResponse);
    }

    // Get one offer by ID
    @Transactional(readOnly = true)
    public OfferResponse getOfferById(Long id) {
        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Offer not found"));

        return mapToResponse(offer);
    }

    // Create an offer
    public OfferResponse createOffer(
            OfferRequest request,
            AuthenticatedUser user) {

        if (!"COMPANY".equals(user.role())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only companies can publish offers");
        }

        Company company = companyRepository.findById(user.id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Company not found"));

        Offer offer = new Offer();

        offer.setTitle(request.title());
        offer.setDescription(request.description());
        offer.setLocation(request.location());
        offer.setCategory(request.category());
        offer.setDuration(request.duration());
        offer.setType(request.type());

        offer.setCompanyOwner(company);
        offer.setStatus("PUBLISHED");

        Offer savedOffer = offerRepository.save(offer);

        return mapToResponse(savedOffer);
    }

    // Update an existing offer
    public OfferResponse updateOffer(
            Long id,
            OfferRequest request,
            AuthenticatedUser user) {

        Offer existingOffer = offerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Offer not found"));

        boolean isAdmin = "ADMIN".equals(user.role());

        boolean isOwner = existingOffer.getCompanyOwner() != null
                && existingOffer.getCompanyOwner().getId().equals(user.id());

        if (!isAdmin && !isOwner) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "You cannot modify this offer");
        }

        existingOffer.setTitle(request.title());
        existingOffer.setDescription(request.description());
        existingOffer.setLocation(request.location());
        existingOffer.setCategory(request.category());
        existingOffer.setDuration(request.duration());
        existingOffer.setType(request.type());

        return mapToResponse(offerRepository.save(existingOffer));
    }

    // Delete an offer
    public void deleteOffer(Long id, AuthenticatedUser user) {

        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Offer not found"));

        boolean isAdmin = "ADMIN".equals(user.role());

        boolean isOwner = offer.getCompanyOwner() != null
                && offer.getCompanyOwner().getId().equals(user.id());

        if (!isAdmin && !isOwner) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot delete this offer");
        }

        // Check whether students have applied
        boolean hasApplications =
                applicationRepository.existsByOffer_Id(id);

        if (hasApplications) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete this offer because students have already applied");
        }

        offerRepository.delete(offer);
    }

    // Search offers with filters and pagination
    @Transactional(readOnly = true)
    public Page<OfferResponse> searchOffers(
            String keyword,
            String location,
            String category,
            String type,
            Pageable pageable) {

        return offerRepository.findAll(
                        OfferSpecification.search(
                                keyword, location, category, type),
                        pageable)
                .map(this::mapToResponse);
    }
}

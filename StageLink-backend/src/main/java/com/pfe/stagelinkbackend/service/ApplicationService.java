
package com.pfe.stagelinkbackend.service;

import com.pfe.stagelinkbackend.dto.ApplicationRequest;
import com.pfe.stagelinkbackend.dto.ApplicationResponse;
import com.pfe.stagelinkbackend.dto.AuthenticatedUser;
import com.pfe.stagelinkbackend.entity.Application;
import com.pfe.stagelinkbackend.entity.Offer;
import com.pfe.stagelinkbackend.entity.Student;
import com.pfe.stagelinkbackend.repository.ApplicationRepository;
import com.pfe.stagelinkbackend.repository.OfferRepository;
import com.pfe.stagelinkbackend.repository.StudentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final OfferRepository offerRepository;
    private final StudentRepository studentRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            OfferRepository offerRepository,
            StudentRepository studentRepository) {

        this.applicationRepository = applicationRepository;
        this.offerRepository = offerRepository;
        this.studentRepository = studentRepository;
    }

    // ==========================================
    // GET ALL APPLICATIONS - ADMIN ONLY
    // ==========================================

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getAllApplications(
            AuthenticatedUser user) {

        requireRole(user, "ADMIN");

        return applicationRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================
    // GET APPLICATION BY ID
    // ==========================================

    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(
            Long id,
            AuthenticatedUser user) {

        Application application = findApplication(id);

        authorizeApplicationAccess(application, user);

        return toResponse(application);
    }

    // ==========================================
    // GET STUDENT'S OWN APPLICATIONS
    // ==========================================

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getMyApplications(
            AuthenticatedUser user) {

        requireRole(user, "STUDENT");

        return applicationRepository
                .findByStudent_Id(user.id())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================
    // GET APPLICATIONS RECEIVED BY A COMPANY
    // ==========================================

    @Transactional(readOnly = true)
    public List<ApplicationResponse> getCompanyApplications(
            AuthenticatedUser user) {

        requireRole(user, "COMPANY");

        return applicationRepository
                .findByOffer_CompanyOwner_Id(user.id())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================
    // CREATE APPLICATION - STUDENT
    // ==========================================

    public ApplicationResponse createApplication(
            ApplicationRequest request,
            AuthenticatedUser user) {

        requireRole(user, "STUDENT");

        Student student = studentRepository.findById(user.id())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student account not found"));

        Offer offer = offerRepository.findById(request.offerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Offer not found"));

        // Only published offers accept applications
        if (!"PUBLISHED".equals(offer.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This offer is not available for applications");
        }

        // Prevent duplicate applications
        if (applicationRepository.existsByStudent_IdAndOffer_Id(
                student.getId(), offer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already applied to this offer");
        }

        Application application = new Application();

        application.setStudent(student);
        application.setOffer(offer);
        application.setApplicationDate(LocalDateTime.now());
        application.setStatus("PENDING");
        application.setCoverLetter(request.coverLetter());

        Application saved = applicationRepository.save(application);

        return toResponse(saved);
    }

    // ==========================================
    // ACCEPT OR REJECT AN APPLICATION
    // ==========================================

    public ApplicationResponse updateApplicationStatus(
            Long applicationId,
            String newStatus,
            AuthenticatedUser user) {

        Application application = findApplication(applicationId);

        if (newStatus == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status is required");
        }

        String status = newStatus.trim().toUpperCase();

        if (!status.equals("ACCEPTED") && !status.equals("REJECTED")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be ACCEPTED or REJECTED");
        }

        boolean isAdmin = user != null
                && "ADMIN".equals(user.role());

        boolean isOwner = user != null
                && "COMPANY".equals(user.role())
                && application.getOffer().getCompanyOwner() != null
                && application.getOffer().getCompanyOwner()
                .getId().equals(user.id());

        if (!isAdmin && !isOwner) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot manage this application");
        }

        // Only pending applications can be processed
        if (!"PENDING".equals(application.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This application has already been processed");
        }

        application.setStatus(status);

        Application savedApplication =
                applicationRepository.save(application);

        return toResponse(savedApplication);
    }

    // ==========================================
    // FIND APPLICATION
    // ==========================================

    private Application findApplication(Long id) {

        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Application not found"));
    }

    // ==========================================
    // CHECK USER ROLE
    // ==========================================

    private void requireRole(
            AuthenticatedUser user,
            String expectedRole) {

        if (user == null || !expectedRole.equals(user.role())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have permission to perform this operation");
        }
    }

    // ==========================================
    // CHECK APPLICATION OWNERSHIP
    // ==========================================

    private void authorizeApplicationAccess(
            Application application,
            AuthenticatedUser user) {

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required");
        }

        // Administrators can access all applications
        if ("ADMIN".equals(user.role())) {
            return;
        }

        // Students can access only their own applications
        if ("STUDENT".equals(user.role())
                && application.getStudent().getId().equals(user.id())) {
            return;
        }

        // Companies can access applications for their own offers
        if ("COMPANY".equals(user.role())
                && application.getOffer().getCompanyOwner() != null
                && application.getOffer().getCompanyOwner()
                .getId().equals(user.id())) {
            return;
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not allowed to access this application");
    }

    // ==========================================
    // CONVERT ENTITY TO RESPONSE DTO
    // ==========================================

    private ApplicationResponse toResponse(Application application) {

        Student student = application.getStudent();
        Offer offer = application.getOffer();

        String companyName = offer.getCompanyOwner().getName();

        return new ApplicationResponse(
                application.getId(),
                student.getId(),
                student.getFirstName() + " " + student.getLastName(),
                student.getEmail(),
                offer.getId(),
                offer.getTitle(),
                companyName,
                application.getApplicationDate(),
                application.getStatus(),
                application.getCoverLetter()
        );
    }
}

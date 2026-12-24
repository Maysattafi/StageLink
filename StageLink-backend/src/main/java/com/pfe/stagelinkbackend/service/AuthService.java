package com.pfe.stagelinkbackend.service;

import com.pfe.stagelinkbackend.dto.AuthResponse;
import com.pfe.stagelinkbackend.dto.LoginRequest;
import com.pfe.stagelinkbackend.dto.RegisterRequest;

import com.pfe.stagelinkbackend.entity.Student;
import com.pfe.stagelinkbackend.entity.Company;
import com.pfe.stagelinkbackend.entity.Admin;

import com.pfe.stagelinkbackend.repository.StudentRepository;
import com.pfe.stagelinkbackend.repository.CompanyRepository;
import com.pfe.stagelinkbackend.repository.AdminRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
@Service
public class AuthService {
    private final AdminRepository adminRepository;
    private final JwtService jwtService;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            StudentRepository studentRepository,
            CompanyRepository companyRepository,
            AdminRepository adminRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // ==========================================
    // REGISTER A STUDENT
    // ==========================================

    public AuthResponse registerStudent(RegisterRequest request) {

        checkEmailAvailability(request.email());

        if (request.firstName() == null ||
                request.firstName().isBlank() ||
                request.lastName() == null ||
                request.lastName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "First name and last name are required"
            );
        }

        Student student = new Student();

        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());

        // Encrypt the password before saving it
        student.setPassword(
                passwordEncoder.encode(request.password())
        );

        student.setUniversity(request.university());
        student.setFieldOfStudy(request.fieldOfStudy());

        // Save student in database
        Student saved = studentRepository.save(student);

        // Generate JWT token
        String token = jwtService.generateToken(
                saved.getId(),
                saved.getEmail(),
                "STUDENT"
        );

        return new AuthResponse(
                saved.getId(),
                saved.getFirstName() + " " + saved.getLastName(),
                saved.getEmail(),
                "STUDENT",
                token
        );
    }

    // ==========================================
    // REGISTER A COMPANY
    // ==========================================

    public AuthResponse registerCompany(RegisterRequest request) {

        checkEmailAvailability(request.email());

        if (request.companyName() == null ||
                request.companyName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Company name is required"
            );
        }

        Company company = new Company();

        company.setName(request.companyName());
        company.setEmail(request.email());

        // Encrypt the password before saving it
        company.setPassword(
                passwordEncoder.encode(request.password())
        );

        company.setDescription(request.description());
        company.setAddress(request.address());

        // Save company in database
        Company saved = companyRepository.save(company);

        // Generate JWT token
        String token = jwtService.generateToken(
                saved.getId(),
                saved.getEmail(),
                "COMPANY"
        );

        return new AuthResponse(
                saved.getId(),
                saved.getName(),
                saved.getEmail(),
                "COMPANY",
                token
        );
    }

    // ==========================================
    // LOGIN
    // ==========================================


    public AuthResponse login(LoginRequest request) {

        // 1. Search for a student
        var student = studentRepository.findByEmail(request.email());

        if (student.isPresent()) {

            Student user = student.get();

            if (!user.isEnabled()) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Your account has been deactivated"
                );
            }

            if (passwordEncoder.matches(
                    request.password(), user.getPassword())) {

                String token = jwtService.generateToken(
                        user.getId(),
                        user.getEmail(),
                        "STUDENT"
                );

                return new AuthResponse(
                        user.getId(),
                        user.getFirstName() + " " + user.getLastName(),
                        user.getEmail(),
                        "STUDENT",
                        token
                );
            }
        }

        // 2. Search for a company
        var company = companyRepository.findByEmail(request.email());

        if (company.isPresent()) {

            Company user = company.get();

            if (!user.isEnabled()) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Your account has been deactivated"
                );
            }

            if (passwordEncoder.matches(
                    request.password(), user.getPassword())) {

                String token = jwtService.generateToken(
                        user.getId(),
                        user.getEmail(),
                        "COMPANY"
                );

                return new AuthResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        "COMPANY",
                        token
                );
            }
        }

        // 3. Search for an administrator
        var admin = adminRepository.findByEmail(request.email());

        if (admin.isPresent()) {

            Admin user = admin.get();

            if (passwordEncoder.matches(
                    request.password(), user.getPassword())) {

                String token = jwtService.generateToken(
                        user.getId(),
                        user.getEmail(),
                        "ADMIN"
                );

                return new AuthResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        "ADMIN",
                        token
                );
            }
        }

        // No account matched
        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
    }


    // ==========================================
    // CHECK EMAIL AVAILABILITY
    // ==========================================

    private void checkEmailAvailability(String email) {

        if (email == null || email.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required"
            );
        }

        if (studentRepository.existsByEmail(email)
                || companyRepository.existsByEmail(email)
                || adminRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }
    }
}

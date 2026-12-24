package com.pfe.stagelinkbackend.service;

import com.pfe.stagelinkbackend.dto.AdminUserResponse;
import com.pfe.stagelinkbackend.entity.Student;
import com.pfe.stagelinkbackend.entity.Company;
import com.pfe.stagelinkbackend.repository.StudentRepository;
import com.pfe.stagelinkbackend.repository.CompanyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class AdminUserService {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;

    public AdminUserService(
            StudentRepository studentRepository,
            CompanyRepository companyRepository
    ) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
    }

    // Get all students and companies
    public List<AdminUserResponse> getAllUsers() {

        List<AdminUserResponse> users = new ArrayList<>();

        for (Student student : studentRepository.findAll()) {
            users.add(new AdminUserResponse(
                    student.getId(),
                    student.getFirstName() + " " + student.getLastName(),
                    student.getEmail(),
                    "STUDENT",
                    student.isEnabled()
            ));
        }

        for (Company company : companyRepository.findAll()) {
            users.add(new AdminUserResponse(
                    company.getId(),
                    company.getName(),
                    company.getEmail(),
                    "COMPANY",
                    company.isEnabled()
            ));
        }

        return users;
    }

    // Activate or deactivate an account
    @Transactional
    public void updateUserStatus(Long id, String role, boolean enabled) {

        if ("STUDENT".equalsIgnoreCase(role)) {

            Student student = studentRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Student not found"
                    ));

            student.setEnabled(enabled);
            studentRepository.save(student);

        } else if ("COMPANY".equalsIgnoreCase(role)) {

            Company company = companyRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Company not found"
                    ));

            company.setEnabled(enabled);
            companyRepository.save(company);

        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid user role"
            );
        }
    }

    // Delete an account
    @Transactional
    public void deleteUser(Long id, String role) {

        if ("STUDENT".equalsIgnoreCase(role)) {

            if (!studentRepository.existsById(id)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Student not found"
                );
            }

            studentRepository.deleteById(id);

        } else if ("COMPANY".equalsIgnoreCase(role)) {

            if (!companyRepository.existsById(id)) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Company not found"
                );
            }

            companyRepository.deleteById(id);

        } else {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid user role"
            );
        }
    }
}
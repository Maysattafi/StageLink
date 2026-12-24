package com.pfe.stagelinkbackend.security;

import com.pfe.stagelinkbackend.dto.AuthenticatedUser;
import com.pfe.stagelinkbackend.entity.Company;
import com.pfe.stagelinkbackend.entity.Student;
import com.pfe.stagelinkbackend.repository.AdminRepository;
import com.pfe.stagelinkbackend.repository.CompanyRepository;
import com.pfe.stagelinkbackend.repository.StudentRepository;
import com.pfe.stagelinkbackend.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final AdminRepository adminRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            StudentRepository studentRepository,
            CompanyRepository companyRepository,
            AdminRepository adminRepository
    ) {
        this.jwtService = jwtService;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // No token: continue as an unauthenticated request.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            AuthenticatedUser user = jwtService.extractUser(token);

            // Authenticate only if the account still exists and is enabled.
            if (user != null && isAccountEnabled(user)) {

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + user.role()
                                        )
                                )
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }

        } catch (Exception exception) {
            // Invalid or expired token: do not authenticate the request.
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAccountEnabled(AuthenticatedUser user) {

        if (user == null) {
            return false;
        }

        if ("STUDENT".equals(user.role())) {
            return studentRepository.findById(user.id())
                    .map(Student::isEnabled)
                    .orElse(false);
        }

        if ("COMPANY".equals(user.role())) {
            return companyRepository.findById(user.id())
                    .map(Company::isEnabled)
                    .orElse(false);
        }

        if ("ADMIN".equals(user.role())) {
            return adminRepository.existsById(user.id());
        }

        return false;
    }
}
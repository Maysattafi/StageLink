
package com.pfe.stagelinkbackend.repository;

import com.pfe.stagelinkbackend.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository
        extends JpaRepository<Application, Long> {

    // Find all applications submitted by a student
    List<Application> findByStudent_Id(Long studentId);

    // Check whether a student already applied to an offer
    boolean existsByStudent_IdAndOffer_Id(
            Long studentId,
            Long offerId
    );
    boolean existsByOffer_Id(Long offerId);

    // Find applications received by a company's offers
    List<Application> findByOffer_CompanyOwner_Id(Long companyId);
}

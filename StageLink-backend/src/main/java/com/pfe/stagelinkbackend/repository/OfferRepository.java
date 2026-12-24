package com.pfe.stagelinkbackend.repository;

import com.pfe.stagelinkbackend.entity.Offer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface OfferRepository
        extends JpaRepository<Offer, Long>,
        JpaSpecificationExecutor<Offer> {

    List<Offer> findByStatus(String status);

    Page<Offer> findByStatus(String status, Pageable pageable);
    List<Offer> findByCompanyOwner_Id(Long companyId);
}
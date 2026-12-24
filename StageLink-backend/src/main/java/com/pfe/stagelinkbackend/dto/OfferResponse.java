
package com.pfe.stagelinkbackend.dto;

public record OfferResponse(

        Long id,
        String title,
        String description,
        String companyName,
        String location,
        String category,
        String duration,
        String type,
        String status

) {}

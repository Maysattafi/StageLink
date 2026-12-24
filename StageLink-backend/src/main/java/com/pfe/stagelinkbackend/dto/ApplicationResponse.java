
package com.pfe.stagelinkbackend.dto;

import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long studentId,
        String studentName,
        String studentEmail,
        Long offerId,
        String offerTitle,
        String companyName,
        LocalDateTime applicationDate,
        String status,
        String coverLetter
) {}

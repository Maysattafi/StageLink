
package com.pfe.stagelinkbackend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ApplicationRequest(

        @NotNull(message = "Offer ID is required")
        @Positive(message = "Offer ID must be positive")
        Long offerId,

        @Size(max = 2000, message = "Cover letter cannot exceed 2000 characters")
        String coverLetter
) {}

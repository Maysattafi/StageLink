
package com.pfe.stagelinkbackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OfferRequest(

        @NotBlank(message = "Title is required")
        @Size(max = 150)
        String title,

        @NotBlank(message = "Description is required")
        @Size(max = 2000)
        String description,

        @NotBlank(message = "Location is required")
        String location,

        @NotBlank(message = "Category is required")
        String category,

        @NotBlank(message = "Duration is required")
        String duration,

        @NotBlank(message = "Internship type is required")
        String type

) {}

package com.anjali.insightflowai.lead;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LeadRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String companyName,
        @NotBlank
        @Pattern(
                regexp = "^(https?://)?([a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$",
                message = "companyWebsite must be a valid domain or URL"
        )
        String companyWebsite,
        String notes
) {
}

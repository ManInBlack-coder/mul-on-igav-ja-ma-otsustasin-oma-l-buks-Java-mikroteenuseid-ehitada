package ee.ministry.applicant.dto;

import ee.ministry.applicant.model.ApplicantType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ApplicantRequest(
        @NotBlank String registryCode,
        @NotBlank String name,
        @NotNull ApplicantType type,
        @Email String email,
        String phone,
        String address
) {
}

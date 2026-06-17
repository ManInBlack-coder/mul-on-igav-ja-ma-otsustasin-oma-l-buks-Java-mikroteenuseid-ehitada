package ee.ministry.applicant.dto;

import ee.ministry.applicant.model.Applicant;
import ee.ministry.applicant.model.ApplicantType;

import java.time.Instant;
import java.util.UUID;

public record ApplicantResponse(
        UUID id,
        String registryCode,
        String name,
        ApplicantType type,
        String email,
        String phone,
        String address,
        Instant createdAt
) {
    public static ApplicantResponse from(Applicant applicant) {
        return new ApplicantResponse(
                applicant.getId(),
                applicant.getRegistryCode(),
                applicant.getName(),
                applicant.getType(),
                applicant.getEmail(),
                applicant.getPhone(),
                applicant.getAddress(),
                applicant.getCreatedAt()
        );
    }
}

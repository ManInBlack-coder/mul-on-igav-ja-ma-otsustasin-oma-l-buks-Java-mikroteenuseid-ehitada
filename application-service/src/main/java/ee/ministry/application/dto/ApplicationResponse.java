package ee.ministry.application.dto;

import ee.ministry.application.model.ApplicationStatus;
import ee.ministry.application.model.SubsidyApplication;
import ee.ministry.application.model.SubsidyType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ApplicationResponse(
        UUID id,
        UUID applicantId,
        UUID parcelId,
        SubsidyType subsidyType,
        ApplicationStatus status,
        BigDecimal requestedAmount,
        BigDecimal approvedAmount,
        Instant submittedAt,
        Instant decidedAt
) {
    public static ApplicationResponse from(SubsidyApplication application) {
        return new ApplicationResponse(
                application.getId(),
                application.getApplicantId(),
                application.getParcelId(),
                application.getSubsidyType(),
                application.getStatus(),
                application.getRequestedAmount(),
                application.getApprovedAmount(),
                application.getSubmittedAt(),
                application.getDecidedAt()
        );
    }
}

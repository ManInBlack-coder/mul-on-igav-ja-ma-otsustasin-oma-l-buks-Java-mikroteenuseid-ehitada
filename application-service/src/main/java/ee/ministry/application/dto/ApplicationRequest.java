package ee.ministry.application.dto;

import ee.ministry.application.model.SubsidyType;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ApplicationRequest(
        @NotNull UUID applicantId,
        @NotNull UUID parcelId,
        @NotNull SubsidyType subsidyType
) {
}

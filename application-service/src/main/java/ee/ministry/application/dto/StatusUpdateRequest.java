package ee.ministry.application.dto;

import ee.ministry.application.model.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull ApplicationStatus status
) {
}

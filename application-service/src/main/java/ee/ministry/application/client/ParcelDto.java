package ee.ministry.application.client;

import java.math.BigDecimal;
import java.util.UUID;

public record ParcelDto(
        UUID id,
        String cadastralNumber,
        BigDecimal areaHectares,
        String landUseType,
        UUID ownerApplicantId,
        String municipality
) {
}

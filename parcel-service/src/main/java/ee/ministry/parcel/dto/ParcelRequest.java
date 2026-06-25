package ee.ministry.parcel.dto;

import ee.ministry.parcel.model.LandUseType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record ParcelRequest(
        @NotBlank String cadastralNumber,
        @NotNull @DecimalMin("0.01") BigDecimal areaHectares,
        @NotNull LandUseType landUseType,
        @NotNull UUID ownerApplicantId,
        String municipality
) {
}

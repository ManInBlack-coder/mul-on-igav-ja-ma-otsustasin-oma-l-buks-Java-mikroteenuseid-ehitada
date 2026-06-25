package ee.ministry.parcel.dto;

import ee.ministry.parcel.model.LandUseType;
import ee.ministry.parcel.model.Parcel;

import java.math.BigDecimal;
import java.util.UUID;

public record ParcelResponse(
        UUID id,
        String cadastralNumber,
        BigDecimal areaHectares,
        LandUseType landUseType,
        UUID ownerApplicantId,
        String municipality
) {
    public static ParcelResponse from(Parcel parcel) {
        return new ParcelResponse(
                parcel.getId(),
                parcel.getCadastralNumber(),
                parcel.getAreaHectares(),
                parcel.getLandUseType(),
                parcel.getOwnerApplicantId(),
                parcel.getMunicipality()
        );
    }
}

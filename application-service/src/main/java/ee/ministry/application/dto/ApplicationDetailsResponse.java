package ee.ministry.application.dto;

import ee.ministry.application.client.ApplicantDto;
import ee.ministry.application.client.ParcelDto;
import ee.ministry.application.model.SubsidyApplication;

public record ApplicationDetailsResponse(
        ApplicationResponse application,
        ApplicantDto applicant,
        ParcelDto parcel
) {
    public static ApplicationDetailsResponse of(SubsidyApplication application, ApplicantDto applicant, ParcelDto parcel) {
        return new ApplicationDetailsResponse(ApplicationResponse.from(application), applicant, parcel);
    }
}

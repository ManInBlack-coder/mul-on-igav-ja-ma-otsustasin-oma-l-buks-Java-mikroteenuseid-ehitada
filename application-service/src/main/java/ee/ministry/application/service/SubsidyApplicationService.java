package ee.ministry.application.service;

import ee.ministry.application.client.ApplicantClient;
import ee.ministry.application.client.ApplicantDto;
import ee.ministry.application.client.ParcelClient;
import ee.ministry.application.client.ParcelDto;
import ee.ministry.application.config.SubsidyRateProperties;
import ee.ministry.application.dto.ApplicationDetailsResponse;
import ee.ministry.application.dto.ApplicationRequest;
import ee.ministry.application.exception.ApplicationNotFoundException;
import ee.ministry.application.exception.InvalidStatusTransitionException;
import ee.ministry.application.model.ApplicationStatus;
import ee.ministry.application.model.SubsidyApplication;
import ee.ministry.application.repository.SubsidyApplicationRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class SubsidyApplicationService {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(ApplicationStatus.SUBMITTED, EnumSet.of(ApplicationStatus.UNDER_REVIEW));
        ALLOWED_TRANSITIONS.put(ApplicationStatus.UNDER_REVIEW, EnumSet.of(ApplicationStatus.APPROVED, ApplicationStatus.REJECTED));
        ALLOWED_TRANSITIONS.put(ApplicationStatus.APPROVED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED_TRANSITIONS.put(ApplicationStatus.REJECTED, EnumSet.noneOf(ApplicationStatus.class));
    }

    private final SubsidyApplicationRepository repository;
    private final ApplicantClient applicantClient;
    private final ParcelClient parcelClient;
    private final SubsidyRateProperties rateProperties;

    public SubsidyApplicationService(SubsidyApplicationRepository repository,
                                      ApplicantClient applicantClient,
                                      ParcelClient parcelClient,
                                      SubsidyRateProperties rateProperties) {
        this.repository = repository;
        this.applicantClient = applicantClient;
        this.parcelClient = parcelClient;
        this.rateProperties = rateProperties;
    }

    public List<SubsidyApplication> findAll() {
        return repository.findAll();
    }

    public SubsidyApplication findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException(id));
    }

    public SubsidyApplication create(ApplicationRequest request) {
        applicantClient.getById(request.applicantId());
        ParcelDto parcel = parcelClient.getById(request.parcelId());

        BigDecimal rate = rateProperties.getRatePerHectare().getOrDefault(request.subsidyType().name(), BigDecimal.ZERO);
        BigDecimal requestedAmount = parcel.areaHectares().multiply(rate).setScale(2, RoundingMode.HALF_UP);

        SubsidyApplication application = new SubsidyApplication();
        application.setApplicantId(request.applicantId());
        application.setParcelId(request.parcelId());
        application.setSubsidyType(request.subsidyType());
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setRequestedAmount(requestedAmount);
        application.setSubmittedAt(Instant.now());
        return repository.save(application);
    }

    public SubsidyApplication updateStatus(UUID id, ApplicationStatus newStatus) {
        SubsidyApplication application = findById(id);
        ApplicationStatus currentStatus = application.getStatus();

        if (!ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(ApplicationStatus.class)).contains(newStatus)) {
            throw new InvalidStatusTransitionException(currentStatus, newStatus);
        }

        application.setStatus(newStatus);
        if (newStatus == ApplicationStatus.APPROVED) {
            application.setApprovedAmount(application.getRequestedAmount());
            application.setDecidedAt(Instant.now());
        } else if (newStatus == ApplicationStatus.REJECTED) {
            application.setDecidedAt(Instant.now());
        }
        return repository.save(application);
    }

    public ApplicationDetailsResponse getDetails(UUID id) {
        SubsidyApplication application = findById(id);
        ApplicantDto applicant = applicantClient.getById(application.getApplicantId());
        ParcelDto parcel = parcelClient.getById(application.getParcelId());
        return ApplicationDetailsResponse.of(application, applicant, parcel);
    }
}

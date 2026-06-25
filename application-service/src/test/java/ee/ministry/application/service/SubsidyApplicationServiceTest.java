package ee.ministry.application.service;

import ee.ministry.application.client.ApplicantClient;
import ee.ministry.application.client.ApplicantDto;
import ee.ministry.application.client.ParcelClient;
import ee.ministry.application.client.ParcelDto;
import ee.ministry.application.config.SubsidyRateProperties;
import ee.ministry.application.dto.ApplicationRequest;
import ee.ministry.application.exception.ApplicationNotFoundException;
import ee.ministry.application.exception.InvalidStatusTransitionException;
import ee.ministry.application.model.ApplicationStatus;
import ee.ministry.application.model.SubsidyApplication;
import ee.ministry.application.model.SubsidyType;
import ee.ministry.application.repository.SubsidyApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SubsidyApplicationServiceTest {

    @Mock
    private SubsidyApplicationRepository repository;

    @Mock
    private ApplicantClient applicantClient;

    @Mock
    private ParcelClient parcelClient;

    private SubsidyApplicationService service;

    @BeforeEach
    void setUp() {
        SubsidyRateProperties rateProperties = new SubsidyRateProperties();
        rateProperties.setRatePerHectare(Map.of(
                "AREA_PAYMENT", new BigDecimal("120.00"),
                "ORGANIC_FARMING", new BigDecimal("200.00")
        ));
        service = new SubsidyApplicationService(repository, applicantClient, parcelClient, rateProperties);
    }

    @Test
    void createCalculatesRequestedAmountFromAreaAndRate() {
        UUID applicantId = UUID.randomUUID();
        UUID parcelId = UUID.randomUUID();
        ApplicationRequest request = new ApplicationRequest(applicantId, parcelId, SubsidyType.AREA_PAYMENT);

        when(applicantClient.getById(applicantId)).thenReturn(
                new ApplicantDto(applicantId, "123", "Jaan Tamm", "PRIVATE_PERSON", "a@b.ee", "555", "Tartu", "2026-01-01"));
        when(parcelClient.getById(parcelId)).thenReturn(
                new ParcelDto(parcelId, "1:2:3", new BigDecimal("10.00"), "ARABLE", applicantId, "Tartu vald"));
        when(repository.save(any(SubsidyApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubsidyApplication result = service.create(request);

        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(result.getRequestedAmount()).isEqualTo(new BigDecimal("1200.00"));
    }

    @Test
    void updateStatusFromSubmittedToUnderReviewSucceeds() {
        UUID id = UUID.randomUUID();
        SubsidyApplication application = new SubsidyApplication();
        application.setId(id);
        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setRequestedAmount(new BigDecimal("1200.00"));

        when(repository.findById(id)).thenReturn(Optional.of(application));
        when(repository.save(any(SubsidyApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubsidyApplication result = service.updateStatus(id, ApplicationStatus.UNDER_REVIEW);

        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.UNDER_REVIEW);
    }

    @Test
    void updateStatusToApprovedSetsApprovedAmountAndDecidedAt() {
        UUID id = UUID.randomUUID();
        SubsidyApplication application = new SubsidyApplication();
        application.setId(id);
        application.setStatus(ApplicationStatus.UNDER_REVIEW);
        application.setRequestedAmount(new BigDecimal("1200.00"));

        when(repository.findById(id)).thenReturn(Optional.of(application));
        when(repository.save(any(SubsidyApplication.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SubsidyApplication result = service.updateStatus(id, ApplicationStatus.APPROVED);

        assertThat(result.getStatus()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(result.getApprovedAmount()).isEqualTo(new BigDecimal("1200.00"));
        assertThat(result.getDecidedAt()).isNotNull();
    }

    @Test
    void updateStatusRejectsInvalidTransition() {
        UUID id = UUID.randomUUID();
        SubsidyApplication application = new SubsidyApplication();
        application.setId(id);
        application.setStatus(ApplicationStatus.SUBMITTED);

        when(repository.findById(id)).thenReturn(Optional.of(application));

        assertThatThrownBy(() -> service.updateStatus(id, ApplicationStatus.APPROVED))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void findByIdThrowsWhenApplicationDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ApplicationNotFoundException.class);
    }
}

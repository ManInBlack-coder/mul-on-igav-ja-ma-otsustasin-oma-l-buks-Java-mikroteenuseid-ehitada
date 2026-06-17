package ee.ministry.applicant.service;

import ee.ministry.applicant.dto.ApplicantRequest;
import ee.ministry.applicant.exception.ApplicantNotFoundException;
import ee.ministry.applicant.exception.DuplicateRegistryCodeException;
import ee.ministry.applicant.model.Applicant;
import ee.ministry.applicant.model.ApplicantType;
import ee.ministry.applicant.repository.ApplicantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicantServiceTest {

    @Mock
    private ApplicantRepository repository;

    private ApplicantService service;

    @BeforeEach
    void setUp() {
        service = new ApplicantService(repository);
    }

    @Test
    void createSavesNewApplicantWhenRegistryCodeIsUnique() {
        ApplicantRequest request = new ApplicantRequest(
                "12345678", "Jaan Tamm", ApplicantType.PRIVATE_PERSON, "jaan@example.com", "5555555", "Tartu");
        when(repository.existsByRegistryCode("12345678")).thenReturn(false);
        when(repository.save(any(Applicant.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Applicant result = service.create(request);

        assertThat(result.getRegistryCode()).isEqualTo("12345678");
        assertThat(result.getName()).isEqualTo("Jaan Tamm");
        verify(repository).save(any(Applicant.class));
    }

    @Test
    void createThrowsWhenRegistryCodeAlreadyExists() {
        ApplicantRequest request = new ApplicantRequest(
                "12345678", "Jaan Tamm", ApplicantType.PRIVATE_PERSON, "jaan@example.com", "5555555", "Tartu");
        when(repository.existsByRegistryCode("12345678")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateRegistryCodeException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void findByIdThrowsWhenApplicantDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ApplicantNotFoundException.class);
    }
}

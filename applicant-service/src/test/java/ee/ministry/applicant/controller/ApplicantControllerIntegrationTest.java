package ee.ministry.applicant.controller;

import ee.ministry.applicant.TestcontainersConfiguration;
import ee.ministry.applicant.dto.ApplicantRequest;
import ee.ministry.applicant.dto.ApplicantResponse;
import ee.ministry.applicant.model.ApplicantType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApplicantControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createAndFetchApplicantRoundTrip() {
        ApplicantRequest request = new ApplicantRequest(
                "98765432", "Mari Mets OÜ", ApplicantType.LEGAL_ENTITY, "mari@example.com", "5123456", "Viljandi");

        ResponseEntity<ApplicantResponse> createResponse =
                restTemplate.postForEntity("/api/applicants", request, ApplicantResponse.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        ApplicantResponse created = createResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.id()).isNotNull();

        ResponseEntity<ApplicantResponse> getResponse =
                restTemplate.getForEntity("/api/applicants/" + created.id(), ApplicantResponse.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().registryCode()).isEqualTo("98765432");
        assertThat(getResponse.getBody().name()).isEqualTo("Mari Mets OÜ");
    }

    @Test
    void createWithDuplicateRegistryCodeReturnsConflict() {
        ApplicantRequest request = new ApplicantRequest(
                "11122233", "Test Talu", ApplicantType.PRIVATE_PERSON, "test@example.com", "5000000", "Pärnu");

        restTemplate.postForEntity("/api/applicants", request, ApplicantResponse.class);
        ResponseEntity<ApplicantResponse> secondResponse =
                restTemplate.postForEntity("/api/applicants", request, ApplicantResponse.class);

        assertThat(secondResponse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }
}

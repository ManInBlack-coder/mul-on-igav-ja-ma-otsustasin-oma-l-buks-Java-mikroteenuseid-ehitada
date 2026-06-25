package ee.ministry.application.controller;

import com.github.tomakehurst.wiremock.WireMockServer;
import ee.ministry.application.TestcontainersConfiguration;
import ee.ministry.application.dto.ApplicationRequest;
import ee.ministry.application.dto.ApplicationResponse;
import ee.ministry.application.dto.StatusUpdateRequest;
import ee.ministry.application.model.ApplicationStatus;
import ee.ministry.application.model.SubsidyType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SubsidyApplicationControllerIntegrationTest {

    private static WireMockServer wireMockServer;

    @Autowired
    private TestRestTemplate restTemplate;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        wireMockServer = new WireMockServer(0);
        wireMockServer.start();
        registry.add("applicant-service.base-url", () -> "http://localhost:" + wireMockServer.port());
        registry.add("parcel-service.base-url", () -> "http://localhost:" + wireMockServer.port());
    }

    @BeforeEach
    void resetStubs() {
        wireMockServer.resetAll();
    }

    @AfterEach
    void tearDown() {
        wireMockServer.resetAll();
    }

    @Test
    void createApplicationValidatesApplicantAndParcelAndCalculatesAmount() {
        UUID applicantId = UUID.randomUUID();
        UUID parcelId = UUID.randomUUID();

        wireMockServer.stubFor(get(urlEqualTo("/api/applicants/" + applicantId))
                .willReturn(okJson("""
                        {"id":"%s","registryCode":"123","name":"Jaan Tamm","type":"PRIVATE_PERSON","email":"a@b.ee","phone":"555","address":"Tartu","createdAt":"2026-01-01T00:00:00Z"}
                        """.formatted(applicantId))));

        wireMockServer.stubFor(get(urlEqualTo("/api/parcels/" + parcelId))
                .willReturn(okJson("""
                        {"id":"%s","cadastralNumber":"1:2:3","areaHectares":10.00,"landUseType":"ARABLE","ownerApplicantId":"%s","municipality":"Tartu vald"}
                        """.formatted(parcelId, applicantId))));

        ApplicationRequest request = new ApplicationRequest(applicantId, parcelId, SubsidyType.AREA_PAYMENT);

        ResponseEntity<ApplicationResponse> createResponse =
                restTemplate.postForEntity("/api/applications", request, ApplicationResponse.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        ApplicationResponse created = createResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.status()).isEqualTo(ApplicationStatus.SUBMITTED);
        assertThat(created.requestedAmount()).isEqualByComparingTo("1200.00");

        ResponseEntity<ApplicationResponse> reviewResponse = restTemplate.exchange(
                "/api/applications/" + created.id() + "/status",
                HttpMethod.PATCH,
                new org.springframework.http.HttpEntity<>(new StatusUpdateRequest(ApplicationStatus.UNDER_REVIEW)),
                ApplicationResponse.class);
        assertThat(reviewResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(reviewResponse.getBody().status()).isEqualTo(ApplicationStatus.UNDER_REVIEW);

        ResponseEntity<ApplicationResponse> approveResponse = restTemplate.exchange(
                "/api/applications/" + created.id() + "/status",
                HttpMethod.PATCH,
                new org.springframework.http.HttpEntity<>(new StatusUpdateRequest(ApplicationStatus.APPROVED)),
                ApplicationResponse.class);
        assertThat(approveResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(approveResponse.getBody().status()).isEqualTo(ApplicationStatus.APPROVED);
        assertThat(approveResponse.getBody().approvedAmount()).isEqualByComparingTo("1200.00");
    }

    @Test
    void createApplicationReturnsBadRequestWhenApplicantDoesNotExist() {
        UUID applicantId = UUID.randomUUID();
        UUID parcelId = UUID.randomUUID();

        wireMockServer.stubFor(get(urlEqualTo("/api/applicants/" + applicantId))
                .willReturn(notFound()));

        ApplicationRequest request = new ApplicationRequest(applicantId, parcelId, SubsidyType.AREA_PAYMENT);

        ResponseEntity<ApplicationResponse> response =
                restTemplate.postForEntity("/api/applications", request, ApplicationResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}

package ee.ministry.application.client;

import ee.ministry.application.exception.RemoteApplicantNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class ApplicantClient {

    private final RestClient restClient;

    public ApplicantClient(@Qualifier("applicantRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public ApplicantDto getById(UUID applicantId) {
        try {
            return restClient.get()
                    .uri("/api/applicants/{id}", applicantId)
                    .retrieve()
                    .body(ApplicantDto.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RemoteApplicantNotFoundException(applicantId);
        }
    }
}

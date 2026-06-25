package ee.ministry.application.client;

import ee.ministry.application.exception.RemoteParcelNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class ParcelClient {

    private final RestClient restClient;

    public ParcelClient(@Qualifier("parcelRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public ParcelDto getById(UUID parcelId) {
        try {
            return restClient.get()
                    .uri("/api/parcels/{id}", parcelId)
                    .retrieve()
                    .body(ParcelDto.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new RemoteParcelNotFoundException(parcelId);
        }
    }
}

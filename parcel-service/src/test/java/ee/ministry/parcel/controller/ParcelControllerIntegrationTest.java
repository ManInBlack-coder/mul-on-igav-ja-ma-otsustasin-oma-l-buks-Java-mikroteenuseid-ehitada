package ee.ministry.parcel.controller;

import ee.ministry.parcel.TestcontainersConfiguration;
import ee.ministry.parcel.dto.ParcelRequest;
import ee.ministry.parcel.dto.ParcelResponse;
import ee.ministry.parcel.model.LandUseType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ParcelControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void createAndFetchParcelRoundTrip() {
        ParcelRequest request = new ParcelRequest(
                "77777:111:2222", new BigDecimal("12.30"), LandUseType.PASTURE, UUID.randomUUID(), "Viljandi vald");

        ResponseEntity<ParcelResponse> createResponse =
                restTemplate.postForEntity("/api/parcels", request, ParcelResponse.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        ParcelResponse created = createResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.id()).isNotNull();

        ResponseEntity<ParcelResponse> getResponse =
                restTemplate.getForEntity("/api/parcels/" + created.id(), ParcelResponse.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().cadastralNumber()).isEqualTo("77777:111:2222");
        assertThat(getResponse.getBody().landUseType()).isEqualTo(LandUseType.PASTURE);
    }
}

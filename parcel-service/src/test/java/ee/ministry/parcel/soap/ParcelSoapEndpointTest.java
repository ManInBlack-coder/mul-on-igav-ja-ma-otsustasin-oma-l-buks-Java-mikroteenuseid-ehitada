package ee.ministry.parcel.soap;

import ee.ministry.parcel.exception.ParcelNotFoundException;
import ee.ministry.parcel.model.LandUseType;
import ee.ministry.parcel.model.Parcel;
import ee.ministry.parcel.service.ParcelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.ws.test.server.MockWebServiceClient;
import org.springframework.ws.test.server.RequestCreators;
import org.springframework.ws.test.server.ResponseMatchers;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ParcelSoapEndpointTest {

    private MockWebServiceClient client;
    private ParcelService parcelService;

    @BeforeEach
    void setUp() {
        parcelService = mock(ParcelService.class);
        ParcelSoapEndpoint endpoint = new ParcelSoapEndpoint(parcelService);

        org.springframework.context.support.StaticApplicationContext applicationContext =
                new org.springframework.context.support.StaticApplicationContext();
        applicationContext.getBeanFactory().registerSingleton("parcelSoapEndpoint", endpoint);
        applicationContext.refresh();

        client = MockWebServiceClient.createClient(applicationContext);
    }

    @Test
    void returnsParcelDetailsWhenFound() throws Exception {
        UUID ownerId = UUID.fromString("11111111-2222-3333-4444-555555555555");
        Parcel parcel = new Parcel();
        parcel.setCadastralNumber("12345:678:9012");
        parcel.setAreaHectares(new BigDecimal("4.50"));
        parcel.setLandUseType(LandUseType.ARABLE);
        parcel.setOwnerApplicantId(ownerId);
        parcel.setMunicipality("Tartu vald");

        when(parcelService.findByCadastralNumber("12345:678:9012")).thenReturn(parcel);

        client.sendRequest(RequestCreators.withPayload(new ClassPathResource("soap/get-parcel-request.xml")))
                .andExpect(ResponseMatchers.noFault())
                .andExpect(ResponseMatchers.payload(new ClassPathResource("soap/get-parcel-response.xml")));
    }

    @Test
    void returnsEmptyResponseWhenNotFound() throws Exception {
        when(parcelService.findByCadastralNumber("00000:000:0000"))
                .thenThrow(new ParcelNotFoundException("00000:000:0000"));

        client.sendRequest(RequestCreators.withPayload(new ClassPathResource("soap/get-parcel-not-found-request.xml")))
                .andExpect(ResponseMatchers.noFault())
                .andExpect(ResponseMatchers.payload(new ClassPathResource("soap/get-parcel-not-found-response.xml")));
    }
}

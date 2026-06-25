package ee.ministry.parcel.soap;

import ee.ministry.parcel.exception.ParcelNotFoundException;
import ee.ministry.parcel.model.Parcel;
import ee.ministry.parcel.service.ParcelService;
import ee.ministry.parcel.soap.generated.GetParcelByCadastralNumberRequest;
import ee.ministry.parcel.soap.generated.GetParcelByCadastralNumberResponse;
import ee.ministry.parcel.soap.generated.ParcelDetails;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
public class ParcelSoapEndpoint {

    private static final String NAMESPACE_URI = "http://ministry.ee/parcel/soap";

    private final ParcelService parcelService;

    public ParcelSoapEndpoint(ParcelService parcelService) {
        this.parcelService = parcelService;
    }

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "getParcelByCadastralNumberRequest")
    @ResponsePayload
    public GetParcelByCadastralNumberResponse getParcelByCadastralNumber(
            @RequestPayload GetParcelByCadastralNumberRequest request) {
        GetParcelByCadastralNumberResponse response = new GetParcelByCadastralNumberResponse();
        try {
            Parcel parcel = parcelService.findByCadastralNumber(request.getCadastralNumber());
            ParcelDetails details = new ParcelDetails();
            details.setCadastralNumber(parcel.getCadastralNumber());
            details.setAreaHectares(parcel.getAreaHectares());
            details.setLandUseType(parcel.getLandUseType().name());
            details.setOwnerApplicantId(parcel.getOwnerApplicantId().toString());
            details.setMunicipality(parcel.getMunicipality());
            response.setParcel(details);
        } catch (ParcelNotFoundException ex) {
            // leave response.parcel unset (minOccurs="0") to signal "not found" to the SOAP client
        }
        return response;
    }
}

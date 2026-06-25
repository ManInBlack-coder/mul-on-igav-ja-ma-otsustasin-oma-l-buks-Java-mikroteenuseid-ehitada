package ee.ministry.application.exception;

import java.util.UUID;

public class RemoteParcelNotFoundException extends RuntimeException {

    public RemoteParcelNotFoundException(UUID parcelId) {
        super("Parcel not found in parcel-service: " + parcelId);
    }
}

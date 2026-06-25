package ee.ministry.parcel.exception;

import java.util.UUID;

public class ParcelNotFoundException extends RuntimeException {

    public ParcelNotFoundException(UUID id) {
        super("Parcel not found: " + id);
    }

    public ParcelNotFoundException(String cadastralNumber) {
        super("Parcel not found for cadastral number: " + cadastralNumber);
    }
}

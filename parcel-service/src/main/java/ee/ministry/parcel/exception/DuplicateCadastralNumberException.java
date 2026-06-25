package ee.ministry.parcel.exception;

public class DuplicateCadastralNumberException extends RuntimeException {

    public DuplicateCadastralNumberException(String cadastralNumber) {
        super("Parcel with cadastral number already exists: " + cadastralNumber);
    }
}

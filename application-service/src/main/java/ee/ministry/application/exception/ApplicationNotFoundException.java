package ee.ministry.application.exception;

import java.util.UUID;

public class ApplicationNotFoundException extends RuntimeException {

    public ApplicationNotFoundException(UUID id) {
        super("Subsidy application not found: " + id);
    }
}

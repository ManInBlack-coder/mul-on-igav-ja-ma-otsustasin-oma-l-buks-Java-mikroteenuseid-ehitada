package ee.ministry.applicant.exception;

public class DuplicateRegistryCodeException extends RuntimeException {

    public DuplicateRegistryCodeException(String registryCode) {
        super("Applicant with registry code already exists: " + registryCode);
    }
}

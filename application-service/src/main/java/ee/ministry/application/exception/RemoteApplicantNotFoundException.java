package ee.ministry.application.exception;

import java.util.UUID;

public class RemoteApplicantNotFoundException extends RuntimeException {

    public RemoteApplicantNotFoundException(UUID applicantId) {
        super("Applicant not found in applicant-service: " + applicantId);
    }
}

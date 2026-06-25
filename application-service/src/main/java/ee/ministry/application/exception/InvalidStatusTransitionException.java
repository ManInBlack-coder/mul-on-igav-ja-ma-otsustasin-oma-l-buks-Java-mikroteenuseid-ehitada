package ee.ministry.application.exception;

import ee.ministry.application.model.ApplicationStatus;

public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(ApplicationStatus from, ApplicationStatus to) {
        super("Cannot transition subsidy application from " + from + " to " + to);
    }
}

package tn.esprit.ecoschool.scoring.common.exception;

/** A business rule is violated (duplicate, resource in use...) -> HTTP 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
